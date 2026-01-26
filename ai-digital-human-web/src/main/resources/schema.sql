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

-- v1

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

-- v2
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

-- 章节摘要表 用于存储每章生成后的 摘要 + 关键事件
CREATE TABLE IF NOT EXISTS novel_db.chapter_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    summary TEXT COMMENT '章节摘要（AI生成）',
    key_events TEXT COMMENT '章节关键事件，JSON或逗号分隔',
    character_states TEXT COMMENT '本章角色状态，JSON形式存储',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chapter_id (chapter_id)
);

-- 角色状态表,如果你希望在整本小说中跟踪每章后 角色状态的变化
CREATE TABLE IF NOT EXISTS novel_db.character_state (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL,
    chapter_id BIGINT COMMENT '更新状态的章节ID',
    character_name VARCHAR(50),
    mood VARCHAR(50),
    goal TEXT,
    relationship TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- 虚拟陪伴

-- 用户表：存储平台用户
CREATE TABLE IF NOT EXISTS user_db.app_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- 角色表：用户自定义角色
CREATE TABLE IF NOT EXISTS user_db.lover_character (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    name VARCHAR(50) NOT NULL COMMENT '角色名',
    gender VARCHAR(10) COMMENT '性别，如 male/female',
    personality VARCHAR(255) COMMENT '性格描述',
    description TEXT COMMENT '角色详细描述或背景'
);

-- 场景/剧情表
CREATE TABLE IF NOT EXISTS user_db.story_scenario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '场景ID',
    name VARCHAR(50) NOT NULL COMMENT '场景名称',
    description TEXT COMMENT '场景描述或剧情背景'
);

-- 对话历史表：存储用户与AI的对话内容
CREATE TABLE IF NOT EXISTS user_db.chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '对话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    scenario_id BIGINT COMMENT '场景ID',
    role ENUM('user','ai') NOT NULL COMMENT '对话角色：用户/AI',
    content TEXT NOT NULL COMMENT '对话内容',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- 用户自定义提示词模板
CREATE TABLE IF NOT EXISTS user_db.prompt_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    character_id BIGINT NOT NULL COMMENT '角色ID',
    name VARCHAR(50) NOT NULL COMMENT '模板名称',
    template TEXT NOT NULL COMMENT '提示词模板内容',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- TTS 音频表
-- 用于存储 AI 回复对应的语音信息（支持缓存、回放、复用）
CREATE TABLE IF NOT EXISTS user_db.tts_audio (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    chat_id BIGINT COMMENT '关联的聊天记录ID（chat_history.id）',
    voice VARCHAR(50) COMMENT '使用的语音类型，如 zh-CN-YunxiaNeural',
    audio_url VARCHAR(255) COMMENT '语音存储地址（可为本地路径 / OSS / CDN URL）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
);

-- 角色情绪状态表
-- 用于记录用户与某个角色之间的长期情绪值（-100 ~ 100）
CREATE TABLE IF NOT EXISTS user_db.emotion_state (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT COMMENT '用户ID',
    character_id BIGINT COMMENT '角色ID',
    emotion_value INT COMMENT '情绪值，范围 -100（极度生气）~ 100（极度亲密）',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间'
);