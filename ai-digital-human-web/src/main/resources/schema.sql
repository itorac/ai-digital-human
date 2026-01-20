-- 创建两个 schema
CREATE SCHEMA IF NOT EXISTS user_db;
CREATE SCHEMA IF NOT EXISTS order_db;


CREATE TABLE IF NOT EXISTS user_db.sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64),
    password VARCHAR(64),
    cn_name VARCHAR(64),
    email VARCHAR(128),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sys_user_username_email(username,email)
);

CREATE TABLE IF NOT EXISTS order_db.t_order (
    id           BIGINT NOT NULL PRIMARY KEY,
    product_name VARCHAR(255),
    user_id      BIGINT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product_name(product_name),
    INDEX idx_user_id(user_id)
);

-- 小说主表
CREATE TABLE IF NOT EXISTS user_db.novel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT '小说标题',
    author VARCHAR(100) COMMENT '作者',
    genre VARCHAR(100) COMMENT '类型，如玄幻、都市等',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft（草稿）, generating（生成中）, completed（完成）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_novel_title_genre(title,genre)
);

-- 章节表
CREATE TABLE IF NOT EXISTS user_db.chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    chapter_number INT NOT NULL COMMENT '章节序号，从1开始',
    title VARCHAR(255) COMMENT '章节标题',
    content CLOB COMMENT '章节正文内容，支持大文本',
    word_count INT DEFAULT 0 COMMENT '字数统计',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending, generating, completed, failed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_id(novel_id),
    INDEX idx_title(title)
);