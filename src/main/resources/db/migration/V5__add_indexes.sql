CREATE INDEX idx_products_created_on ON products(created_on);
CREATE INDEX idx_products_name ON products(product_name);
CREATE INDEX idx_items_product_id ON items(product_id);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
