CREATE TABLE tbl_categories
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    type       VARCHAR(50),
    icon       VARCHAR(255),
    profile_id BIGINT NOT NULL,
    CONSTRAINT fk_profile FOREIGN KEY (profile_id) REFERENCES tbl_profiles (id)
);