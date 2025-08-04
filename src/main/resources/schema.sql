CREATE TABLE roles (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role_id BIGINT,
                       FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE tierconfig (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             start_value INT NOT NULL,
                             end_value INT,
                             price DOUBLE NOT NULL
);
