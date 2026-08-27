package com.bellwinter.blog.module.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bellwinter.blog.common.PageResult;
import com.bellwinter.blog.common.exception.BusinessException;
import com.bellwinter.blog.entity.Category;
import com.bellwinter.blog.entity.Post;
import com.bellwinter.blog.entity.Setting;
import com.bellwinter.blog.entity.Tag;
import com.bellwinter.blog.mapper.CategoryMapper;
import com.bellwinter.blog.mapper.PostMapper;
import com.bellwinter.blog.mapper.SettingMapper;
import com.bellwinter.blog.mapper.TagMapper;
import com.bellwinter.blog.mapper.VisitorUserMapper;
import com.bellwinter.blog.module.admin.dto.AdminPostRequest;
import com.bellwinter.blog.module.admin.dto.SettingsForm;
import com.bellwinter.blog.utils.RedisCache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final Set<String> STATUSES = Set.of("draft", "published", "archived");

    /** 文章列表缓存前缀（与 BlogServiceImpl.CACHE_POSTS_PREFIX 保持一致） */
    private static final String CACHE_POSTS_PREFIX = "blog:posts:";

    /** 站点设置缓存键（与 BlogServiceImpl.CACHE_SETTINGS 保持一致） */
    private static final String CACHE_SETTINGS = "blog:settings";

    private final PostMapper postMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final VisitorUserMapper visitorUserMapper;
    private final SettingMapper settingMapper;
    private final RedisCache redisCache;

    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("postCount", postMapper.selectCount(null));
        result.put("categoryCount", categoryMapper.selectCount(null));
        result.put("tagCount", tagMapper.selectCount(null));
        result.put("visitorCount", visitorUserMapper.selectCount(null));
        result.put("totalViews", postMapper.sumViews());
        return result;
    }

    public PageResult<Post> posts(long page, long size, String status, String keyword) {
        LambdaQueryWrapper<Post> query = new LambdaQueryWrapper<Post>().orderByDesc(Post::getCreatedAt);
        if (StringUtils.hasText(status)) query.eq(Post::getStatus, status.trim());
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper.like(Post::getTitle, value).or().like(Post::getSlug, value));
        }
        return PageResult.of(postMapper.selectPage(new Page<>(page, size), query));
    }

    public Map<String, Object> post(Integer id) {
        Post entity = requiredPost(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", entity.getId());
        result.put("slug", entity.getSlug());
        result.put("title", entity.getTitle());
        result.put("excerpt", entity.getExcerpt());
        result.put("content", entity.getContent());
        result.put("coverImage", entity.getCoverImage());
        result.put("status", entity.getStatus());
        result.put("categoryId", entity.getCategoryId());
        result.put("authorId", entity.getAuthorId());
        result.put("views", entity.getViews());
        result.put("isFeatured", entity.getIsFeatured());
        result.put("publishedAt", entity.getPublishedAt());
        result.put("createdAt", entity.getCreatedAt());
        result.put("updatedAt", entity.getUpdatedAt());
        result.put("tagIds", postMapper.selectTagIds(id));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Post createPost(AdminPostRequest request, Integer authorId) {
        ensureSlugAvailable(request.getSlug(), null);
        Post post = apply(new Post(), request);
        post.setAuthorId(authorId);
        post.setViews(0);
        postMapper.insert(post);
        replaceTags(post.getId(), request.getTagIds());
        evictPostsCache();
        return post;
    }

    @Transactional(rollbackFor = Exception.class)
    public Post updatePost(Integer id, AdminPostRequest request) {
        Post post = requiredPost(id);
        ensureSlugAvailable(request.getSlug(), id);
        LocalDateTime previousPublishedAt = post.getPublishedAt();
        apply(post, request);
        if ("published".equals(post.getStatus()) && previousPublishedAt != null) {
            post.setPublishedAt(previousPublishedAt);
        }
        postMapper.updateById(post);
        replaceTags(id, request.getTagIds());
        evictPostsCache();
        return post;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Integer id) {
        requiredPost(id);
        postMapper.deleteTags(id);
        postMapper.deleteById(id);
        evictPostsCache();
    }

    public List<Category> categories() {
        return categoryMapper.selectAllWithPostCount();
    }

    public Category saveCategory(Integer id, Category input) {
        input.setId(id);
        if (id == null) categoryMapper.insert(input); else categoryMapper.updateById(input);
        return input;
    }

    public void deleteCategory(Integer id) {
        categoryMapper.deleteById(id);
    }

    public List<Map<String, Object>> tags() {
        return tagMapper.selectAllTags();
    }

    public Tag saveTag(Integer id, Tag input) {
        input.setId(id);
        if (id == null) tagMapper.insert(input); else tagMapper.updateById(input);
        return input;
    }

    public void deleteTag(Integer id) {
        tagMapper.deleteById(id);
    }

    /**
     * 后台读取全部站点设置（走数据库直读，不受公开接口缓存影响，便于表单回显）
     */
    public Map<String, String> getSettings() {
        Map<String, String> result = new LinkedHashMap<>();
        for (Setting s : settingMapper.selectList(null)) {
            result.put(s.getKey(), s.getValue());
        }
        return result;
    }

    /**
     * 保存站点设置（7 个可维护字段，逐 key upsert），保存后清公开接口缓存
     * 保证前台刷新立即生效（否则 GET /api/blog/settings 有 5 分钟 Redis 缓存）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSettings(SettingsForm form) {
        if (form == null) {
            throw new BusinessException(400, "设置不能为空");
        }
        Map<String, String> values = new LinkedHashMap<>();
        values.put("site_name", form.getSiteName());
        values.put("site_description", form.getSiteDescription());
        values.put("site_url", form.getSiteUrl());
        values.put("footer_text", form.getFooterText());
        values.put("social_github", form.getSocialGithub());
        values.put("social_twitter", form.getSocialTwitter());
        values.put("posts_per_page", form.getPostsPerPage());

        for (Map.Entry<String, String> entry : values.entrySet()) {
            upsertSetting(entry.getKey(), entry.getValue());
        }

        // 清缓存：让前台 GET /api/blog/settings 立即读到新值
        redisCache.delete(CACHE_SETTINGS);
    }

    private void upsertSetting(String key, String value) {
        Setting setting = settingMapper.selectById(key);
        if (setting == null) {
            Setting s = new Setting();
            s.setKey(key);
            s.setValue(value);
            s.setUpdatedAt(LocalDateTime.now());
            settingMapper.insert(s);
        } else {
            setting.setValue(value);
            setting.setUpdatedAt(LocalDateTime.now());
            settingMapper.updateById(setting);
        }
    }

    /**
     * 文章增删改后清空文章列表缓存（blog:posts:*）
     * 否则前台首页读旧缓存看不到新文章（5 分钟 TTL 快照）
     */
    private void evictPostsCache() {
        redisCache.deleteByPattern(CACHE_POSTS_PREFIX + "*");
    }

    private Post requiredPost(Integer id) {
        Post post = postMapper.selectById(id);
        if (post == null) throw new BusinessException(404, "文章不存在");
        return post;
    }

    private void ensureSlugAvailable(String slug, Integer ignoredId) {
        LambdaQueryWrapper<Post> query = new LambdaQueryWrapper<Post>().eq(Post::getSlug, slug.trim());
        if (ignoredId != null) query.ne(Post::getId, ignoredId);
        if (postMapper.selectCount(query) > 0) throw new BusinessException(409, "slug 已存在");
    }

    private Post apply(Post post, AdminPostRequest request) {
        String status = StringUtils.hasText(request.getStatus()) ? request.getStatus() : "draft";
        if (!STATUSES.contains(status)) throw new BusinessException(400, "文章状态无效");
        post.setSlug(request.getSlug().trim());
        post.setTitle(request.getTitle().trim());
        post.setExcerpt(request.getExcerpt());
        post.setContent(request.getContent());
        post.setCoverImage(request.getCoverImage());
        post.setStatus(status);
        post.setCategoryId(request.getCategoryId());
        post.setIsFeatured(Integer.valueOf(1).equals(request.getIsFeatured()) ? 1 : 0);
        post.setPublishedAt("published".equals(status) ? LocalDateTime.now() : null);
        return post;
    }

    private void replaceTags(Integer postId, List<Integer> tagIds) {
        postMapper.deleteTags(postId);
        if (tagIds != null) tagIds.stream().distinct().forEach(tagId -> postMapper.insertTag(postId, tagId));
    }
}
