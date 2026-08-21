CREATE TABLE events (
                        event_id INT AUTO_INCREMENT PRIMARY KEY,
                        event_code VARCHAR(50) NOT NULL UNIQUE,
                        title VARCHAR(150) NOT NULL,
                        description VARCHAR(1000),
                        location VARCHAR(150) NOT NULL,
                        event_date TIMESTAMP NOT NULL,
                        capacity INT NOT NULL,
                        category VARCHAR(100) NOT NULL
);