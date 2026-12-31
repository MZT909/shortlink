CREATE DATABASE IF NOT EXISTS shortlink DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE shortlink;

-- 短链接表：id 由号段模式生成，短码由 id 做 Base62 编码得到
CREATE TABLE IF NOT EXISTS short_link (
    id           BIGINT       NOT NULL COMMENT '主键（号段模式生成）',
    short_code   VARCHAR(16)  NOT NULL COMMENT '短码（Base62）',
    original_url VARCHAR(2048) NOT NULL COMMENT '原始长链接',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_short_code (short_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
