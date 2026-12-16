CREATE TABLE users (
                       id          BIGSERIAL PRIMARY KEY,
                       email       VARCHAR(150) NOT NULL UNIQUE,
                       password    VARCHAR(255) NOT NULL,
                       role        VARCHAR(20)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
                       created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);