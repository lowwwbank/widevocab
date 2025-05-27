CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(255),
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    language VARCHAR(10)
);
