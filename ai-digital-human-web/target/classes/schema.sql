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