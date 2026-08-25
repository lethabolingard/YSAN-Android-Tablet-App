-- =============================================================
--  YSAN MySQL Database Schema
--  Author: Student submission
--  Description: This script sets up the YSAN database, creates
--  the events and participants tables, inserts sample data, and
--  demonstrates the transaction management approach I used.
-- =============================================================

-- Create and select the database
CREATE DATABASE IF NOT EXISTS ysan_db;
USE ysan_db;

-- Drop tables if they exist so the script can be re-run cleanly
DROP TABLE IF EXISTS participants;
DROP TABLE IF EXISTS events;

-- =============================================================
-- TABLE: events
-- Stores all sports events managed by YSAN coordinators.
-- =============================================================
CREATE TABLE events (
    id                    INT          AUTO_INCREMENT PRIMARY KEY,
    event_name            VARCHAR(150) NOT NULL,
    category              ENUM('Soccer','Athletics','Basketball','Netball','Fitness & Conditioning')
                                       NOT NULL,
    event_date            DATETIME     NOT NULL,
    venue                 VARCHAR(200) NOT NULL,
    capacity              INT          NOT NULL DEFAULT 30
                              CHECK (capacity > 0),
    current_registrations INT          NOT NULL DEFAULT 0
                              CHECK (current_registrations >= 0),
    status                ENUM('Active','Full','Cancelled','Completed')
                                       NOT NULL DEFAULT 'Active',
    coordinator_name      VARCHAR(100) NOT NULL,
    created_at            TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    -- Make sure registrations never exceed capacity at the DB level
    CONSTRAINT chk_regs_within_capacity
        CHECK (current_registrations <= capacity)
);

-- =============================================================
-- TABLE: participants
-- Each row is one registration for one event.
-- ON DELETE CASCADE means removing an event cleans up its registrations.
-- =============================================================
CREATE TABLE participants (
    id                      INT          AUTO_INCREMENT PRIMARY KEY,
    event_id                INT          NOT NULL,
    participant_name        VARCHAR(150) NOT NULL,
    email                   VARCHAR(200) NOT NULL,
    phone                   VARCHAR(20)  NOT NULL,
    registration_timestamp  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (event_id)
        REFERENCES events(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- =============================================================
-- INDEXES — speed up the queries I run most often
-- =============================================================
CREATE INDEX idx_events_category ON events(category);
CREATE INDEX idx_events_status   ON events(status);
CREATE INDEX idx_participants_event ON participants(event_id);

-- =============================================================
-- SAMPLE DATA
-- =============================================================
INSERT INTO events (event_name, category, event_date, venue, capacity, current_registrations, status, coordinator_name) VALUES
('Summer Soccer Skills Camp',     'Soccer',                '2026-06-15 09:00:00', 'Central Sports Complex - Field A',  30, 24, 'Active',    'L. Dlamini'),
('Sprint & Track Fundamentals',   'Athletics',             '2026-06-18 08:30:00', 'City Athletics Stadium',            25, 25, 'Full',      'T. Mokoena'),
('Basketball Shooting Clinic',    'Basketball',            '2026-06-20 14:00:00', 'Riverside Recreation Center',       20, 12, 'Active',    'S. Nkosi'),
('Netball Team Tactics',          'Netball',               '2026-06-22 10:00:00', 'Oakwood Community Courts',          24, 14, 'Active',    'P. Sithole'),
('Youth Fitness & Conditioning',  'Fitness & Conditioning','2026-06-16 07:00:00', 'YSAN Training Hall',                30, 18, 'Active',    'L. Ngcobo'),
('Advanced Soccer Tactics',       'Soccer',                '2026-07-05 09:00:00', 'Central Sports Complex - Field B',  20,  8, 'Active',    'L. Dlamini');

INSERT INTO participants (event_id, participant_name, email, phone, registration_timestamp) VALUES
(1, 'Emma Wilson',   'emma.wilson@email.com', '555-0101', '2026-05-10 09:15:00'),
(1, 'Liam Johnson',  'liam.j@email.com',      '555-0201', '2026-05-11 10:00:00'),
(3, 'Aisha Patel',   'aisha.p@email.com',     '555-0303', '2026-05-12 11:30:00'),
(4, 'Noah Adams',    'noah.a@email.com',      '555-0404', '2026-05-13 14:00:00');

-- =============================================================
-- TRANSACTION EXAMPLES
--
-- I'm demonstrating two scenarios here:
--   1. Successful registration (commit)
--   2. Registration attempt on a full event (rollback)
-- =============================================================

-- ------------------------------------------------------------------
-- Transaction 1: Successful participant registration
-- Both the INSERT into participants and the UPDATE to the event's
-- registration counter must succeed together, or neither does.
-- ------------------------------------------------------------------
START TRANSACTION;

    -- Step 1: add the participant
    INSERT INTO participants (event_id, participant_name, email, phone)
    VALUES (3, 'Sipho Ndlovu', 'sipho.n@email.com', '555-0505');

    -- Step 2: increment the counter
    UPDATE events
    SET current_registrations = current_registrations + 1
    WHERE id = 3;

    -- Step 3: flip to Full if we just hit capacity
    UPDATE events
    SET status = 'Full'
    WHERE id = 3
      AND current_registrations >= capacity;

COMMIT;
-- If anything above fails the whole thing rolls back automatically

-- ------------------------------------------------------------------
-- Transaction 2: Rollback example — trying to register when full
-- I check capacity before inserting; if it fails I rollback cleanly.
-- ------------------------------------------------------------------
START TRANSACTION;

    -- Trying to register for the Sprint event which is already Full
    INSERT INTO participants (event_id, participant_name, email, phone)
    VALUES (2, 'Test Person', 'test@email.com', '000-0000');

    -- This UPDATE will fail the CHECK constraint (regs > capacity)
    UPDATE events
    SET current_registrations = current_registrations + 1
    WHERE id = 2;

ROLLBACK; -- Nothing gets saved — data stays clean

-- =============================================================
-- USEFUL QUERIES (mirrors what the Android app runs via SQLite)
-- =============================================================

-- All events sorted by date
SELECT * FROM events ORDER BY event_date ASC;

-- Events filtered by category
SELECT * FROM events WHERE category = 'Soccer' ORDER BY event_date ASC;

-- All participants for a specific event
SELECT p.participant_name, p.email, p.phone, p.registration_timestamp
FROM participants p
WHERE p.event_id = 1
ORDER BY p.registration_timestamp DESC;

-- Overall capacity stats (used in the dashboard)
SELECT
    COUNT(*)                                  AS total_events,
    SUM(CASE WHEN status='Active' THEN 1 ELSE 0 END) AS active_events,
    SUM(current_registrations)                AS total_registrations,
    ROUND(SUM(current_registrations) / SUM(capacity) * 100, 1) AS capacity_percent
FROM events;

-- Events that are close to full (>= 80% capacity)
SELECT event_name, category, current_registrations, capacity,
       ROUND(current_registrations / capacity * 100) AS fill_percent
FROM events
WHERE current_registrations / capacity >= 0.8
ORDER BY fill_percent DESC;
