package com.bellwinter.blog.module.star.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.exception.BusinessException;
import com.bellwinter.blog.entity.Star;
import com.bellwinter.blog.mapper.StarMapper;
import com.bellwinter.blog.module.star.service.StarService;
import com.bellwinter.blog.utils.RedisCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 星空足迹 · 访客点亮实现
 *
 * 规则：
 * 1. 星星坐标 = IP 哈希固定生成（同一 IP 位置永不变）
 * 2. 每 IP 只能点亮一次（Redis 查重 + DB UNIQUE KEY 兜底）
 * 3. 星星列表 + 计数 Redis 缓存 1 小时；星星本身永久存 MySQL
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StarServiceImpl implements StarService {

    /** 星星列表缓存 key */
    private static final String STARS_CACHE_KEY = "stars:list";
    /** 缓存时长：1 小时（与方案确认一致） */
    private static final long CACHE_TTL_SECONDS = 3600L;

    private final StarMapper starMapper;
    private final RedisCache redisCache;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> listStars() {
        // 1. 读缓存（1 小时内所有访客看到同一份列表 + 计数）
        Object cached = redisCache.get(STARS_CACHE_KEY);
        if (cached instanceof Map) {
            return (Map<String, Object>) cached;
        }
        // 2. 缓存未命中 → 回源 MySQL（星星永久保留，只查不改）
        List<Star> stars = starMapper.selectList(
                new LambdaQueryWrapper<Star>().orderByAsc(Star::getId)
        );
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", stars.size());
        result.put("stars", stars.stream().map(StarServiceImpl::toVO).collect(Collectors.toList()));
        // 3. 写缓存 1 小时
        redisCache.set(STARS_CACHE_KEY, result, CACHE_TTL_SECONDS, TimeUnit.SECONDS);
        return result;
    }

    @Override
    public Map<String, Object> lightStar(String ip) {
        if (ip == null || ip.isBlank()) {
            throw new BusinessException(400, "无法获取访客 IP");
        }
        // 1. 查重（Redis 快速判断，避免无效 DB 写入）
        Star existing = starMapper.selectOne(
                new LambdaQueryWrapper<Star>().eq(Star::getIp, ip).last("LIMIT 1")
        );
        if (existing != null) {
            throw new BusinessException(409, "你已点亮过这片星空");
        }
        // 2. 生成固定坐标（IP 哈希 → x/y 百分比）
        double[] pos = hashToPosition(ip);
        Star star = new Star();
        star.setIp(ip);
        star.setX(round2(pos[0]));
        star.setY(round2(pos[1]));
        star.setCreatedAt(LocalDateTime.now());
        try {
            starMapper.insert(star);
        } catch (DuplicateKeyException e) {
            // 并发下 UNIQUE KEY 兜底
            throw new BusinessException(409, "你已点亮过这片星空");
        }
        // 3. 清除列表缓存（下个访客读到新星星），次数实时可见
        redisCache.delete(STARS_CACHE_KEY);
        // 4. 返回新星 + 最新总数
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("x", star.getX());
        result.put("y", star.getY());
        result.put("total", starMapper.selectCount(null));
        return result;
    }

    @Override
    public Map<String, Object> myStar(String ip) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (ip == null || ip.isBlank()) {
            result.put("lighted", false);
            return result;
        }
        Star mine = starMapper.selectOne(
                new LambdaQueryWrapper<Star>().eq(Star::getIp, ip).last("LIMIT 1")
        );
        if (mine == null) {
            result.put("lighted", false);
        } else {
            result.put("lighted", true);
            Map<String, Object> my = new LinkedHashMap<>();
            my.put("x", mine.getX());
            my.put("y", mine.getY());
            result.put("my", my);
        }
        return result;
    }

    @Override
    public PageResult<Map<String, Object>> listStarsAdmin(long page, long size) {
        Page<Star> paged = starMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Star>().orderByDesc(Star::getId)
        );
        // 管理端返回含 IP（仅 ROLE_ADMIN 可见）
        return PageResult.of(paged, star -> {
            Map<String, Object> vo = new LinkedHashMap<>();
            vo.put("id", star.getId());
            vo.put("ip", star.getIp());
            vo.put("x", star.getX());
            vo.put("y", star.getY());
            vo.put("createdAt", star.getCreatedAt());
            return vo;
        });
    }

    @Override
    public void deleteStar(Long id) {
        if (starMapper.selectById(id) == null) {
            throw new BusinessException(404, "星星不存在");
        }
        starMapper.deleteById(id);
        // 删除后清理列表缓存，前台下次读到新列表
        redisCache.delete(STARS_CACHE_KEY);
    }

    /** 对外星星数据（剔除 ip 隐私字段） */
    private static Map<String, Object> toVO(Star star) {
        Map<String, Object> vo = new LinkedHashMap<>();
        vo.put("x", star.getX());
        vo.put("y", star.getY());
        vo.put("createdAt", star.getCreatedAt());
        return vo;
    }

    /** IP 哈希 → 固定坐标 (x%, y%)，保证分布均匀且互不重叠概率高 */
    private static double[] hashToPosition(String ip) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(ip.getBytes(StandardCharsets.UTF_8));
            // 取前 4 字节构造 0~1 均匀值
            long v = ((digest[0] & 0xFFL) << 24) | ((digest[1] & 0xFFL) << 16)
                    | ((digest[2] & 0xFFL) << 8) | (digest[3] & 0xFFL);
            double u1 = v / (double) 0xFFFFFFFFL;
            long w = ((digest[4] & 0xFFL) << 24) | ((digest[5] & 0xFFL) << 16)
                    | ((digest[6] & 0xFFL) << 8) | (digest[7] & 0xFFL);
            double u2 = w / (double) 0xFFFFFFFFL;
            // 留边距 5%~95%，避免星星贴边
            double x = 5 + u1 * 90;
            double y = 5 + u2 * 90;
            return new double[]{round2(x), round2(y)};
        } catch (NoSuchAlgorithmException e) {
            // MD5 必然存在，仅作兜底
            double h = Math.abs(ip.hashCode());
            return new double[]{round2(5 + (h % 900) / 10.0), round2(5 + ((h / 900) % 900) / 10.0)};
        }
    }

    private static double round2(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
