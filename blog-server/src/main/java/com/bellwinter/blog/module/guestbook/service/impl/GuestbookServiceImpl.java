package com.bellwinter.blog.module.guestbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.exception.BusinessException;
import com.bellwinter.blog.entity.GuestbookMessage;
import com.bellwinter.blog.entity.GuestbookWord;
import com.bellwinter.blog.mapper.GuestbookMessageMapper;
import com.bellwinter.blog.mapper.GuestbookWordMapper;
import com.bellwinter.blog.module.guestbook.service.GuestbookService;
import com.bellwinter.blog.utils.RedisCache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 时空留言实现
 *
 * 规则：
 * 1. 署名：每次发布随机生成 5 位小写字母（如 gfgrd）
 * 2. 限频：同一 IP 每 48 小时最多发布 1 条（Redis 记录，DB 兜底）
 * 3. 内容：只能由词库词组合，不允许自由输入
 */
@Service
@RequiredArgsConstructor
public class GuestbookServiceImpl implements GuestbookService {

    /** 限频窗口：每 IP 每 2 天 1 条 */
    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(48);

    /** Redis 限频 key 前缀 */
    private static final String RATE_KEY_PREFIX = "guestbook:rate:";

    /** 随机署名字符集 */
    private static final String ALIAS_CHARS = "abcdefghijklmnopqrstuvwxyz";

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final int MAX_WORDS = 6;
    private static final int MAX_CONTENT_LENGTH = 120;

    private final GuestbookMessageMapper messageMapper;
    private final GuestbookWordMapper wordMapper;
    private final RedisCache redisCache;

    @Override
    public PageResult<Map<String, Object>> listMessages(long page, long size) {
        Page<GuestbookMessage> paged = messageMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<GuestbookMessage>().orderByDesc(GuestbookMessage::getCreatedAt)
        );
        // 对外响应剔除 ip 字段（隐私）
        return PageResult.of(paged, msg -> {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", msg.getId());
            vo.put("alias", msg.getAlias());
            vo.put("content", msg.getContent());
            vo.put("createdAt", msg.getCreatedAt());
            return vo;
        });
    }

    @Override
    public PageResult<Map<String, Object>> listMessagesAdmin(long page, long size) {
        Page<GuestbookMessage> paged = messageMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<GuestbookMessage>().orderByDesc(GuestbookMessage::getCreatedAt)
        );
        // 管理端返回含 IP（仅 ROLE_ADMIN 可见）
        return PageResult.of(paged, msg -> {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", msg.getId());
            vo.put("alias", msg.getAlias());
            vo.put("content", msg.getContent());
            vo.put("ip", msg.getIp());
            vo.put("createdAt", msg.getCreatedAt());
            return vo;
        });
    }

    @Override
    public List<GuestbookWord> listWords() {
        return wordMapper.selectList(
                new LambdaQueryWrapper<GuestbookWord>()
                        .eq(GuestbookWord::getActive, 1)
                        .orderByAsc(GuestbookWord::getSortOrder)
        );
    }

    @Override
    public GuestbookMessage postMessage(String ip, List<String> wordIds) {
        // 1. IP 限频检查（Redis 优先，命中直接拦）
        String rateKey = RATE_KEY_PREFIX + ip;
        Object lastPost = redisCache.get(rateKey);
        if (lastPost != null) {
            throw new BusinessException(429, "你已留言，请 2 天后再来");
        }
        // DB 兜底：查该 IP 最近一条留言时间
        GuestbookMessage latest = messageMapper.selectOne(
                new LambdaQueryWrapper<GuestbookMessage>()
                        .eq(GuestbookMessage::getIp, ip)
                        .orderByDesc(GuestbookMessage::getCreatedAt)
                        .last("LIMIT 1")
        );
        if (latest != null) {
            Duration elapsed = Duration.between(latest.getCreatedAt(), LocalDateTime.now());
            if (elapsed.compareTo(RATE_LIMIT_WINDOW) < 0) {
                long remainSeconds = RATE_LIMIT_WINDOW.minus(elapsed).toSeconds();
                throw new BusinessException(429,
                        "你已留言，约 " + formatRemain(remainSeconds) + " 后可再次留言");
            }
        }

        // 2. 词库校验：wordIds 必须全部是启用中的词，且数量受限
        if (wordIds == null || wordIds.isEmpty()) {
            throw new BusinessException(400, "请至少选择一个词");
        }
        if (wordIds.size() > MAX_WORDS) {
            throw new BusinessException(400, "最多选择 " + MAX_WORDS + " 个词");
        }
        List<GuestbookWord> validWords = wordMapper.selectList(
                new LambdaQueryWrapper<GuestbookWord>()
                        .eq(GuestbookWord::getActive, 1)
                        .in(GuestbookWord::getId, wordIds)
        );
        if (validWords.size() != wordIds.size()) {
            throw new BusinessException(400, "包含无效的词，请重新选择");
        }
        // 按用户选择顺序拼接（用词库词文本，而不是 ID）
        Map<Integer, GuestbookWord> byId = new LinkedHashMap<>();
        validWords.forEach(w -> byId.put(w.getId(), w));
        StringBuilder content = new StringBuilder();
        for (String wid : wordIds) {
            GuestbookWord word = byId.get(Integer.valueOf(wid));
            if (content.length() > 0) content.append("·");
            content.append(word.getWordZh());
        }
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new BusinessException(400, "留言内容过长");
        }

        // 3. 落库
        GuestbookMessage message = new GuestbookMessage();
        message.setAlias(randomAlias());
        message.setIp(ip);
        message.setContent(content.toString());
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);

        // 4. 写 Redis 限频
        redisCache.set(rateKey, message.getCreatedAt().toString(), RATE_LIMIT_WINDOW.toMillis(), TimeUnit.MILLISECONDS);

        // 返回时剔除 ip
        message.setIp(null);
        return message;
    }

    @Override
    public Map<String, Object> myStatus(String ip) {
        Map<String, Object> result = new LinkedHashMap<>();
        Object lastPost = redisCache.get(RATE_KEY_PREFIX + ip);
        if (lastPost != null) {
            LocalDateTime lastTime = LocalDateTime.parse(lastPost.toString());
            long remainSeconds = RATE_LIMIT_WINDOW.minus(Duration.between(lastTime, LocalDateTime.now())).toSeconds();
            result.put("canPost", false);
            result.put("remainSeconds", Math.max(remainSeconds, 0));
        } else {
            result.put("canPost", true);
            result.put("remainSeconds", 0L);
        }
        return result;
    }
    @Override
    public void deleteMessage(Long id) {
        if (messageMapper.selectById(id) == null) {
            throw new BusinessException(404, "留言不存在");
        }
        messageMapper.deleteById(id);
    }

    private String randomAlias() {
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            sb.append(ALIAS_CHARS.charAt(RANDOM.nextInt(ALIAS_CHARS.length())));
        }
        return sb.toString();
    }

    private String formatRemain(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) return hours + " 小时 " + minutes + " 分钟";
        return minutes + " 分钟";
    }
}
