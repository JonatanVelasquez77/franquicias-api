CREATE TABLE franchises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL
);

CREATE TABLE branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    franchise_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    CONSTRAINT fk_branches_franchise FOREIGN KEY (franchise_id) REFERENCES franchises (id)
);

CREATE INDEX idx_branches_franchise ON branches (franchise_id);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    stock INT NOT NULL,
    CONSTRAINT fk_products_branch FOREIGN KEY (branch_id) REFERENCES branches (id),
    CONSTRAINT chk_products_stock CHECK (stock >= 0)
);

CREATE INDEX idx_products_branch ON products (branch_id);
