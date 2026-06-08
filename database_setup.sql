DROP DATABASE IF EXISTS voting_system;
CREATE DATABASE voting_system;
USE voting_system;

-- 1. USERS TABLE
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE
);

-- 2. POLLS TABLE
CREATE TABLE polls (
    id INT AUTO_INCREMENT PRIMARY KEY,
    question VARCHAR(255) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE
);

-- 3. POLL OPTIONS TABLE (WITH ON DELETE CASCADE)
CREATE TABLE poll_options (
    id INT AUTO_INCREMENT PRIMARY KEY,
    poll_id INT NOT NULL,
    option_text VARCHAR(255) NOT NULL,
    FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE
);

-- 4. VOTES TABLE (WITH ON DELETE CASCADE & DOUBLE VOTING PROTECTION)
CREATE TABLE votes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    poll_id INT NOT NULL,
    option_id INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (poll_id) REFERENCES polls(id) ON DELETE CASCADE,
    FOREIGN KEY (option_id) REFERENCES poll_options(id) ON DELETE CASCADE,
    -- Composite unique key physically prevents a user from voting multiple times in the same poll
    CONSTRAINT unique_user_poll_vote UNIQUE (user_id, poll_id)
);

-- =============================================
-- SEED DATA (Default users and initial polls)
-- =============================================

-- Default Users
INSERT INTO users (username, password, is_admin) VALUES 
('admin', 'admin123', TRUE), 
('jan', '1234', FALSE), 
('anna', '1234', FALSE), 
('tomek', '1234', FALSE), 
('kasia', '1234', FALSE);

-- Poll 1
INSERT INTO polls (question) VALUES ('Which programming language to start with?');
INSERT INTO poll_options (poll_id, option_text) VALUES (1, 'Python'), (1, 'Java'), (1, 'C++'), (1, 'JavaScript');

-- Poll 2
INSERT INTO polls (question) VALUES ('What platform do you play on?');
INSERT INTO poll_options (poll_id, option_text) VALUES (2, 'PC'), (2, 'PlayStation 5'), (2, 'Xbox'), (2, 'Switch');

-- Poll 3
INSERT INTO polls (question) VALUES ('Pineapple on pizza?');
INSERT INTO poll_options (poll_id, option_text) VALUES (3, 'Yes!'), (3, 'No!'), (3, 'I do not care');

-- Poll 4
INSERT INTO polls (question) VALUES ('Favorite season of the year?');
INSERT INTO poll_options (poll_id, option_text) VALUES (4, 'Spring'), (4, 'Summer'), (4, 'Autumn'), (4, 'Winter');

-- Poll 5
INSERT INTO polls (question) VALUES ('Plans for the weekend?');
INSERT INTO poll_options (poll_id, option_text) VALUES (5, 'Studying'), (5, 'Party'), (5, 'Resting');

SELECT * FROM polls;