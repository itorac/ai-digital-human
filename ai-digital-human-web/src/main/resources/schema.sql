-- 创建三个 schema
CREATE SCHEMA IF NOT EXISTS user_db;
CREATE SCHEMA IF NOT EXISTS order_db;
CREATE SCHEMA IF NOT EXISTS novel_db;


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


-- 小说主表（novel）
CREATE TABLE IF NOT EXISTS novel_db.novel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '小说标题',
    genre VARCHAR(100) COMMENT '题材/类型',
    author VARCHAR(100) COMMENT '作者名',
    outline TEXT COMMENT '整体故事大纲',
    target_chapters INT COMMENT '目标章节数（预计写多少章）',
    current_chapters INT DEFAULT 0 COMMENT '当前已生成章节数',
    current_word_count INT DEFAULT 0 COMMENT '当前总字数',
    status VARCHAR(30) DEFAULT 'draft' COMMENT 'draft / writing / completed / paused',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);


-- 章节表（chapter）
CREATE TABLE IF NOT EXISTS novel_db.chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL COMMENT '所属小说ID',
    chapter_number INT NOT NULL COMMENT '章节序号，从1开始',
    title VARCHAR(255) COMMENT '章节标题',
    latest_version_id BIGINT COMMENT '当前生效的内容版本ID',
    status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending / generating / completed / failed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_novel_chapter UNIQUE (novel_id, chapter_number),
    INDEX idx_novel_id (novel_id)
);


-- 章节内容版本表（核心表）
CREATE TABLE IF NOT EXISTS novel_db.chapter_content_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    model_name VARCHAR(50) COMMENT '模型名称：gpt-4 / deepseek / qwen',
    prompt_template_id BIGINT COMMENT '使用的Prompt模板ID',
    version INT NOT NULL COMMENT '版本号，从1递增',
    content CLOB COMMENT '章节正文内容',
    word_count INT DEFAULT 0 COMMENT '字数',
    status VARCHAR(20) COMMENT 'success / failed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter_id (chapter_id)
);


-- Prompt 模板表（Prompt Engineering 核心）
CREATE TABLE IF NOT EXISTS novel_db.prompt_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) COMMENT '模板名称',
    scene VARCHAR(50) COMMENT '适用场景：outline / chapter / rewrite / summary',
    template CLOB COMMENT 'Prompt 内容模板',
    version INT DEFAULT 1,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_scene_enabled (scene, enabled)
);

-- 小说长期记忆表（世界观 / 人物 / 剧情）
CREATE TABLE IF NOT EXISTS novel_db.novel_memory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL,
    memory_type VARCHAR(50) COMMENT 'character / world / event / summary',
    content CLOB COMMENT '记忆内容',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_novel_memory (novel_id, memory_type)
);

-- 章节生成任务表（Agent / 异步必备）
CREATE TABLE IF NOT EXISTS novel_db.generation_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL,
    chapter_id BIGINT COMMENT '可为空（如生成大纲）',
    task_type VARCHAR(50) COMMENT 'outline / chapter / rewrite / summary',
    status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending / running / success / failed',
    retry_count INT DEFAULT 0,
    error_message CLOB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_task_status (status)
);

-- 模型调用日志（调优 & 成本分析）
CREATE TABLE IF NOT EXISTS novel_db.llm_call_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_name VARCHAR(50),
    prompt_tokens INT,
    completion_tokens INT,
    total_tokens INT,
    request_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    latency_ms BIGINT,
    related_task_id BIGINT
);

-- AI 自动评分
CREATE TABLE IF NOT EXISTS novel_db.chapter_quality_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_version_id BIGINT NOT NULL COMMENT '章节内容版本ID',
    ai_score INT COMMENT 'AI评分（0-100）',
    human_score INT COMMENT '人工评分（0-100）',
    final_score INT COMMENT '最终评分（人工优先）',
    comment CLOB COMMENT '评价说明',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter_version (chapter_version_id)
);

-- 向量存储
CREATE TABLE IF NOT EXISTS novel_db.novel_memory_vector (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT,
    memory_type VARCHAR(50),
    content CLOB,
    embedding CLOB COMMENT '向量JSON',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
