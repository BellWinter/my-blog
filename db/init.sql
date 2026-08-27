-- ============================================================
-- Nuxt CMS 数据库初始化脚本
-- 独立表结构，无 WordPress 依赖
-- MySQL 8.0+ / utf8mb4 / InnoDB
-- ============================================================

-- 创建数据库（如通过 MYSQL_DATABASE 环境变量已创建则跳过）
CREATE DATABASE IF NOT EXISTS nuxtcms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nuxtcms;

-- -----------------------------------------------------------
-- 用户表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(60) NOT NULL,
  `email` VARCHAR(191) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL COMMENT 'bcrypt hashed',
  `display_name` VARCHAR(120) DEFAULT NULL,
  `role` ENUM('admin', 'editor') NOT NULL DEFAULT 'editor',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1=active 0=disabled',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_username` (`username`),
  UNIQUE KEY `uniq_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 分类表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `categories` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `slug` VARCHAR(191) NOT NULL COMMENT 'URL 友好标识',
  `name` VARCHAR(120) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `parent_id` INT UNSIGNED DEFAULT NULL COMMENT '父分类 ID，NULL=顶级',
  `sort_order` INT NOT NULL DEFAULT 0,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_slug` (`slug`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 标签表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tags` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `slug` VARCHAR(191) NOT NULL,
  `name` VARCHAR(120) NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 文章表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `posts` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `slug` VARCHAR(191) NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `excerpt` TEXT DEFAULT NULL COMMENT '摘要',
  `content` LONGTEXT NOT NULL COMMENT 'HTML 内容',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图 URL',
  `status` ENUM('draft', 'published', 'archived') NOT NULL DEFAULT 'draft',
  `category_id` INT UNSIGNED DEFAULT NULL,
  `author_id` INT UNSIGNED DEFAULT NULL,
  `views` INT UNSIGNED NOT NULL DEFAULT 0,
  `is_featured` TINYINT(1) NOT NULL DEFAULT 0,
  `published_at` TIMESTAMP NULL DEFAULT NULL COMMENT '发布时间',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_slug` (`slug`),
  KEY `idx_status` (`status`),
  KEY `idx_category` (`category_id`),
  KEY `idx_author` (`author_id`),
  KEY `idx_published` (`published_at`),
  KEY `idx_featured` (`is_featured`),
  CONSTRAINT `fk_post_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_post_author` FOREIGN KEY (`author_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 文章-标签关联表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `post_tags` (
  `post_id` INT UNSIGNED NOT NULL,
  `tag_id` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`post_id`, `tag_id`),
  CONSTRAINT `fk_pt_post` FOREIGN KEY (`post_id`) REFERENCES `posts` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pt_tag` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 站点设置表（KV 结构）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `settings` (
  `key` VARCHAR(191) NOT NULL,
  `value` TEXT DEFAULT NULL,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 访客用户表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `visitor_users` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(60) NOT NULL COMMENT '访客登录名',
  `password_hash` VARCHAR(255) DEFAULT NULL COMMENT '预留：密码登录（二期）',
  `email` VARCHAR(191) DEFAULT NULL COMMENT '预留：邮箱登录（二期）',
  `nickname` VARCHAR(60) DEFAULT NULL COMMENT '显示名，默认同 username',
  `visit_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '累计登录次数',
  `last_login_at` TIMESTAMP NULL DEFAULT NULL COMMENT '最近登录时间',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次访问时间',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='访客用户表';

-- -----------------------------------------------------------
-- 访客访问日志表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `visitor_access_logs` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(60) NOT NULL DEFAULT '' COMMENT '访客注册名',
  `ip` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '访问 IP',
  `user_agent` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '浏览器 User-Agent',
  `log_time` DATETIME NOT NULL COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_ip` (`ip`),
  KEY `idx_log_time` (`log_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='访客访问日志';

-- -----------------------------------------------------------
-- 匿名访客访问日志表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `anonymous_access_logs` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `session_id` VARCHAR(64) NOT NULL COMMENT '匿名访问会话标识',
  `ip` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '访问 IP',
  `user_agent` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '原始浏览器 User-Agent',
  `browser` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '解析后的浏览器',
  `device` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '解析后的设备或操作系统',
  `visit_time` DATETIME NOT NULL COMMENT '进入博客时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_ip` (`ip`),
  KEY `idx_visit_time` (`visit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='匿名访客访问日志';

-- -----------------------------------------------------------
-- 时空留言表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `guestbook_messages` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `alias` CHAR(5) NOT NULL COMMENT '随机5位字母署名',
  `ip` VARCHAR(64) NOT NULL COMMENT '发布者IP(仅用于限频,不对外展示)',
  `content` VARCHAR(120) NOT NULL COMMENT '留言内容(词库词组合)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_ip_created` (`ip`, `created_at`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时空留言';

-- -----------------------------------------------------------
-- 时空留言词库表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `guestbook_words` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `word_zh` VARCHAR(32) NOT NULL COMMENT '中文词',
  `word_en` VARCHAR(32) NOT NULL COMMENT '英文词',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `active` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word_zh` (`word_zh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言词库';

-- -----------------------------------------------------------
-- 星空足迹表（访客点亮，每 IP 一次）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `stars` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT,
  `ip`         VARCHAR(45)  NOT NULL COMMENT '访客IP(IPv4/IPv6)',
  `x`          DECIMAL(5,2) NOT NULL COMMENT '星星x坐标百分比 0-100',
  `y`          DECIMAL(5,2) NOT NULL COMMENT '星星y坐标百分比 0-100',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ip` (`ip`) -- 每个IP只能点亮一次（数据库层兜底）
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访客点亮星星记录';

-- ============================================================
-- 初始数据
-- ============================================================

-- 管理员账号（密码：Admin123456 的 bcrypt hash）
-- 生成方式：node -e "console.log(require('bcryptjs').hashSync('Admin123456',10))"
INSERT INTO `users` (`username`, `email`, `password_hash`, `display_name`, `role`) VALUES
  ('admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq7B3oQPeYqV.U6sRDqQq3oqQXQKQe', 'Administrator', 'admin');

-- 默认分类
INSERT INTO `categories` (`slug`, `name`, `description`, `sort_order`) VALUES
  ('tech',      '技术',    '技术相关文章',  1),
  ('life',      '生活',    '生活随笔',      2),
  ('tutorial',  '教程',    '教程文章',      3);

-- 默认标签
INSERT INTO `tags` (`slug`, `name`) VALUES
  ('nuxt',    'Nuxt'),
  ('docker',  'Docker'),
  ('mysql',   'MySQL'),
  ('nginx',   'Nginx');

-- 示例文章
INSERT INTO `posts` (`slug`, `title`, `excerpt`, `content`, `status`, `category_id`, `author_id`, `is_featured`, `published_at`) VALUES
  ('hello-nuxt-cms',
   '欢迎使用 Nuxt CMS',
   '这是一个基于 Nuxt 3 + MySQL 的内容管理系统，无需 WordPress。',
   '<h2>简介</h2><p>本系统使用 <strong>Nuxt 3</strong> 作为全栈框架，<strong>MySQL 8</strong> 作为数据库，通过 Docker Compose 一键部署。</p><h2>特性</h2><ul><li>SSR 服务端渲染，SEO 友好</li><li>内置管理后台，无需 WordPress</li><li>JWT 鉴权保护 API</li><li>复用宿主机 Nginx + HTTPS</li></ul><p>登录 <code>/admin</code> 即可开始管理内容。</p>',
   'published', 1, 1, 1, NOW()),
  ('docker-deploy-guide',
   'Docker 部署指南',
   '如何使用 Docker Compose 部署 Nuxt CMS。',
   '<h2>部署步骤</h2><ol><li>克隆项目到服务器</li><li>复制 <code>.env.example</code> 为 <code>.env</code></li><li>修改数据库密码和域名</li><li>运行 <code>docker compose up -d --build</code></li><li>配置宿主机 Nginx 反代到 127.0.0.1:3000</li></ol><p>完成后访问你的域名即可看到前台。</p>',
   'published', 3, 1, 0, NOW());

-- 文章标签关联
INSERT INTO `post_tags` (`post_id`, `tag_id`) VALUES
  (1, 1), -- hello-nuxt-cms -> Nuxt
  (1, 2), -- hello-nuxt-cms -> Docker
  (2, 2), -- docker-deploy-guide -> Docker
  (2, 4); -- docker-deploy-guide -> Nginx

-- 默认站点设置
INSERT INTO `settings` (`key`, `value`) VALUES
  ('site_name',        '我的博客'),
  ('site_description', '基于 Nuxt 3 + MySQL 的内容管理系统'),
  ('site_url',         'https://example.com'),
  ('posts_per_page',   '10'),
  ('footer_text',      'Powered by Nuxt CMS'),
  ('social_github',    ''),
  ('social_twitter',   '');

-- 留言词库初始数据（方案A 极简中性词 12个）
INSERT INTO `guestbook_words` (`word_zh`, `word_en`, `sort_order`) VALUES
  ('真不错',   'Nice',        1),
  ('有启发',   'Inspired',    2),
  ('关注了',   'Following',   3),
  ('第一次来', 'First Visit', 4),
  ('加油',     'Keep Going',  5),
  ('学习了',   'Learned',     6),
  ('太酷了',   'Cool',        7),
  ('收藏',     'Fav',         8),
  ('路过打卡', 'Check In',    9),
  ('支持',     'Support',    10),
  ('期待更新', 'Eager',      11),
  ('已阅',     'Read',       12)
ON DUPLICATE KEY UPDATE `word_en` = VALUES(`word_en`), `sort_order` = VALUES(`sort_order`), `active` = 1;
