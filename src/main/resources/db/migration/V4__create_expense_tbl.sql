CREATE TABLE tbl_expenses
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255),
    icon        VARCHAR(255),
    date        DATE,
    amount      DECIMAL(10, 2),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    category_id BIGINT NOT NULL,
    profile_id  BIGINT NOT NULL,
    CONSTRAINT fk_category_expense FOREIGN KEY (category_id) REFERENCES tbl_categories (id),
    CONSTRAINT fk_profile_expense FOREIGN KEY (profile_id) REFERENCES tbl_profiles (id)
);