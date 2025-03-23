CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scanned VARCHAR(1024) not null,
    task VARCHAR(255),
    type VARCHAR(255) not null,
    worker VARCHAR(255),
    create_date TIMESTAMP not null,
    update_date TIMESTAMP,
    minutes INT
);