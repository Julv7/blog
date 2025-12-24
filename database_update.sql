-- 数据库更新脚本
-- 注意：如果字段已存在，请跳过相应的ALTER TABLE语句

-- ============================================
-- 第一部分：基础字段（如果已存在请跳过）
-- ============================================
-- 为User表添加昵称和角色字段（如果nickname已存在，请注释掉下面两行）
-- ALTER TABLE user ADD COLUMN nickname VARCHAR(100) DEFAULT NULL COMMENT '昵称';
-- ALTER TABLE user ADD COLUMN role INT DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员';

-- 将现有用户的昵称设置为用户名（如果昵称为空）
-- UPDATE user SET nickname = name WHERE nickname IS NULL;

-- 为Question表添加隐藏和精选字段（如果已存在，请注释掉下面两行）
-- ALTER TABLE question ADD COLUMN hidden INT DEFAULT 0 COMMENT '是否隐藏：0-显示，1-隐藏';
-- ALTER TABLE question ADD COLUMN featured INT DEFAULT 0 COMMENT '是否精选：0-否，1-是';

-- ============================================
-- 第二部分：个人信息字段（新增，需要执行）
-- ============================================
-- 为用户表添加个人信息字段
-- 如果字段已存在会报错，请手动注释掉已存在的字段

-- 检查并添加age字段（如果已存在请注释掉）
ALTER TABLE user ADD COLUMN age INT DEFAULT NULL COMMENT '年龄';

-- 检查并添加bio字段（如果已存在请注释掉）
ALTER TABLE user ADD COLUMN bio VARCHAR(500) DEFAULT NULL COMMENT '个人简介';

-- 检查并添加email字段（如果已存在请注释掉）
ALTER TABLE user ADD COLUMN email VARCHAR(100) DEFAULT NULL COMMENT '邮箱';

-- ============================================
-- 其他说明
-- ============================================
-- 注意：如果需要设置某个用户为管理员，可以执行以下SQL（将user_id替换为实际的用户ID）
-- UPDATE user SET role = 1 WHERE id = user_id;

