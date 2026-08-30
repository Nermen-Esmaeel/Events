-- liquibase formatted sql
CREATE TABLE events (
            event_id INT AUTO_INCREMENT PRIMARY KEY,
            event_code VARCHAR(50) UNIQUE,
            title VARCHAR(150) NOT NULL,
            description VARCHAR(1000),
            location VARCHAR(150) NOT NULL,
            start_date_time TIMESTAMP NOT NULL,
            end_date_time TIMESTAMP NOT NULL,
            capacity INT NOT NULL,
            category VARCHAR(100) NOT NULL,
            status VARCHAR(20) NOT NULL,
            event_type_id INT NOT NULL,
            deleted_at TIMESTAMP NULL,
            CONSTRAINT fk_event_event_type
            FOREIGN KEY (event_type_id) REFERENCES event_types(id)
);
