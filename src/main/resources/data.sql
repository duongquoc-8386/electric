-- Thêm role mặc định
INSERT INTO roles (name) VALUES ('USER'), ('TECHNICIAN');

-- Tùy chọn thêm người dùng
INSERT INTO users (username, password, role_id)
VALUES
    ('user1', '$2a$10$123456789012345678901uP7XMZApnTeuOEfDeuJ3oGJg', 1),
    ('tech1', '$2a$10$123456789012345678901uP7XMZApnTeuOEfDeuJ3oGJg', 2);

-- Thêm cấu hình bậc thang
INSERT INTO tierconfig (start_value, end_value, price) VALUES
                                                            (0, 50, 1800.0),
                                                            (50, 100, 2000.0),
                                                            (100, 200, 2500.0),
                                                            (200, NULL, 3000.0);
