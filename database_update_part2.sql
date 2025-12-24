-- 数据库更新脚本 - 第二部分（个人信息字段）
-- 如果nickname、role、hidden、featured字段已经存在，请只执行这个脚本

-- 为用户表添加个人信息字段
-- 如果字段已存在会报错，请手动注释掉已存在的字段

-- 添加age字段
ALTER TABLE user ADD COLUMN age INT DEFAULT NULL COMMENT '年龄';

-- 添加bio字段
ALTER TABLE user ADD COLUMN bio VARCHAR(500) DEFAULT NULL COMMENT '个人简介';

-- 添加email字段
ALTER TABLE user ADD COLUMN email VARCHAR(100) DEFAULT NULL COMMENT '邮箱';

