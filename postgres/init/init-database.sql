-- создаем базы и таблицы
CREATE DATABASE users_db;
CREATE DATABASE logging_db;

\c users_db;

CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       username TEXT UNIQUE NOT NULL
);

CREATE TABLE user_schemas (
                              user_id UUID NOT NULL,
                              schema_id TEXT NOT NULL,
                              PRIMARY KEY (user_id, schema_id)
);

-- настройка max_connections
ALTER SYSTEM SET max_connections = 200;