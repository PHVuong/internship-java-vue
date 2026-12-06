CREATE TABLE IF NOT EXISTS app_users (
                                         id UUID PRIMARY KEY,
                                         username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL
    );