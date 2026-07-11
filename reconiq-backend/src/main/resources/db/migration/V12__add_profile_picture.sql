-- V12__add_profile_picture.sql
-- Add profile picture URL column to users table

ALTER TABLE users ADD COLUMN IF NOT EXISTS profile_picture_url VARCHAR(500);

COMMENT ON COLUMN users.profile_picture_url IS 'URL or path to user profile picture';

