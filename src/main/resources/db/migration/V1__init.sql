CREATE TABLE tbl_profiles
(
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(255),
    email             VARCHAR(255) UNIQUE NOT NULL,
    password          VARCHAR(255),
    profile_image_url VARCHAR(255),
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active         BOOLEAN DEFAULT FALSE,
    activate_token    VARCHAR(255)
);