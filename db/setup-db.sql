-- ============================================================
-- 在已有的 wordpress-mysql 中创建 nuxtcms 库 + 用户 + 表结构
-- 执行方式：
--   docker exec -i wordpress-mysql mysql -uroot -p<你的root密码> < db/setup-db.sql
--
-- ⚠️ 适配真实环境:
--   该 MySQL 的 client/connection/results 默认字符集是 latin1
--   (docker exec 执行时不会读 my.cnf),直接导 SQL 中文会乱码
--   所以开头强制 SET NAMES utf8mb4 修正
-- ============================================================

-- 0. 强制本会话字符集(适配 latin1 client 默认环境)
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 1. 创建独立数据库（与 wordpress 库互不干扰）
CREATE DATABASE IF NOT EXISTS nuxtcms
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- 2. 创建专用用户（密码请在下方修改后执行）
--    默认密码 CHANGE_ME  强烈建议改掉
CREATE USER IF NOT EXISTS 'nuxtcms'@'%' IDENTIFIED BY 'CHANGE_ME';

-- 3. 仅授权 nuxtcms 库，不碰 wordpress 库（安全隔离）
GRANT ALL PRIVILEGES ON nuxtcms.* TO 'nuxtcms'@'%';
FLUSH PRIVILEGES;

-- 4. 切换到 nuxtcms 库建表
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
  `status` TINYINT(1) NOT NULL DEFAULT 1,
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
  `slug` VARCHAR(191) NOT NULL,
  `name` VARCHAR(120) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `parent_id` INT UNSIGNED DEFAULT NULL,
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
  `excerpt` TEXT DEFAULT NULL,
  `content` LONGTEXT NOT NULL,
  `cover_image` VARCHAR(500) DEFAULT NULL,
  `status` ENUM('draft', 'published', 'archived') NOT NULL DEFAULT 'draft',
  `category_id` INT UNSIGNED DEFAULT NULL,
  `author_id` INT UNSIGNED DEFAULT NULL,
  `views` INT UNSIGNED NOT NULL DEFAULT 0,
  `is_featured` TINYINT(1) NOT NULL DEFAULT 0,
  `published_at` TIMESTAMP NULL DEFAULT NULL,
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
-- 站点设置表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `settings` (
  `key` VARCHAR(191) NOT NULL,
  `value` TEXT DEFAULT NULL,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 初始数据（仅表为空时写入，避免重复部署报错）
-- ============================================================

-- 管理员账号（密码 Admin123456，登录后请立即修改）
INSERT IGNORE INTO `users` (`id`, `username`, `email`, `password_hash`, `display_name`, `role`) VALUES
  (1, 'admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq7B3oQPeYqV.U6sRDqQq3oqQXQKQe', 'Administrator', 'admin');

INSERT IGNORE INTO `categories` (`id`, `slug`, `name`, `description`, `sort_order`) VALUES
  (1, 'tech',     '技术', '技术相关文章', 1),
  (2, 'life',     '生活', '生活随笔',     2),
  (3, 'tutorial', '教程', '教程文章',     3);

INSERT IGNORE INTO `tags` (`id`, `slug`, `name`) VALUES
  (1, 'nuxt',   'Nuxt'),
  (2, 'docker', 'Docker'),
  (3, 'mysql',  'MySQL'),
  (4, 'nginx',  'Nginx');

INSERT IGNORE INTO `posts` (`id`, `slug`, `title`, `excerpt`, `content`, `status`, `category_id`, `author_id`, `is_featured`, `published_at`) VALUES
  (1, 'hello-nuxt-cms', '欢迎使用 Nuxt CMS', '基于 Nuxt 3 + MySQL，无需 WordPress。',
   '<h2>简介</h2><p>使用 Nuxt 3 + MySQL 8 + Docker Compose 部署，复用宿主机 Nginx + HTTPS。</p><h2>特性</h2><ul><li>SSR 服务端渲染</li><li>内置管理后台</li><li>JWT 鉴权</li></ul><p>登录 <code>/admin</code> 开始管理。</p>',
   'published', 1, 1, 1, NOW()),
  (2, 'docker-deploy-guide', 'Docker 部署指南', '如何用 Docker Compose 部署 Nuxt CMS。',
   '<h2>步骤</h2><ol><li>停 wordpress-app</li><li>建 nuxtcms 库</li><li>docker-compose up -d --build</li><li>Nginx 反代到 127.0.0.1:3001</li></ol>',
   'published', 3, 1, 0, NOW());

INSERT IGNORE INTO `post_tags` (`post_id`, `tag_id`) VALUES
  (1, 1), (1, 2), (2, 2), (2, 4);

INSERT IGNORE INTO `settings` (`key`, `value`) VALUES
  ('site_name',        '我的博客'),
  ('site_description', '基于 Nuxt 3 + MySQL 的内容管理系统'),
  ('site_url',         'https://bellwinter.top'),
  ('posts_per_page',   '10'),
  ('footer_text',      'Powered by Nuxt CMS');
