CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_on TIMESTAMP NOT NULL,
    modified_by VARCHAR(50),
    modified_on TIMESTAMP
);
