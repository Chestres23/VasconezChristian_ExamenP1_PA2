CREATE DATABASE IF NOT EXISTS vasconezchristian_inventory;
USE vasconezchristian_inventory;

CREATE TABLE IF NOT EXISTS device (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    serial VARCHAR(80) NOT NULL,
    category VARCHAR(120) NOT NULL,
    stock INT NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT uk_device_serial UNIQUE (serial)
);
