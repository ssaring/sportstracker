-- SQLite schema update for the SportsTracker database.
-- Schema version 3 changes the table name EXERCISE to ACTIVITY.

ALTER TABLE EXERCISE RENAME TO ACTIVITY;

DELETE FROM META WHERE 1=1;
INSERT INTO META (SCHEMA_VERSION) VALUES (3);
