-- liquibase formatted sql


CREATE TABLE event_types (
             id INT AUTO_INCREMENT PRIMARY KEY,
             name VARCHAR(255) NOT NULL UNIQUE
);

ALTER TABLE events ADD COLUMN event_type_id INT;


ALTER TABLE events ADD CONSTRAINT fk_event_event_type
    FOREIGN KEY (event_type_id) REFERENCES event_types(id);