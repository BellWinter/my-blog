-- ============================================================
-- 时空留言模块迁移（2026-08-05）
-- 表1: guestbook_messages 留言表
-- 表2: guestbook_words   词库表（方案A极简中性词 + 双语字段）
-- 执行方式: mysql -u nuxtcms -p'<密码>' nuxtcms < migration-guestbook.sql
-- ============================================================

CREATE TABLE IF NOT EXISTS guestbook_messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  alias CHAR(5) NOT NULL COMMENT '随机5位字母署名',
  ip VARCHAR(64) NOT NULL COMMENT '发布者IP(仅用于限频,不对外展示)',
  content VARCHAR(120) NOT NULL COMMENT '留言内容(词库词组合)',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  INDEX idx_ip_created (ip, created_at),
  INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='时空留言';

CREATE TABLE IF NOT EXISTS guestbook_words (
  id INT AUTO_INCREMENT PRIMARY KEY,
  word_zh VARCHAR(32) NOT NULL COMMENT '中文词',
  word_en VARCHAR(32) NOT NULL COMMENT '英文词',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  active TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
  UNIQUE KEY uk_word_zh (word_zh)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言词库';

-- 初始词库（方案A 极简中性词 12个）
INSERT INTO guestbook_words (word_zh, word_en, sort_order) VALUES
('真不错', 'Nice', 1),
('有启发', 'Inspired', 2),
('关注了', 'Following', 3),
('第一次来', 'First Visit', 4),
('加油', 'Keep Going', 5),
('学习了', 'Learned', 6),
('太酷了', 'Cool', 7),
('收藏', 'Fav', 8),
('路过打卡', 'Check In', 9),
('支持', 'Support', 10),
('期待更新', 'Eager', 11),
('已阅', 'Read', 12)
ON DUPLICATE KEY UPDATE word_en = VALUES(word_en), sort_order = VALUES(sort_order), active = 1;
