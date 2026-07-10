-- Migration Script: Add Exception Comments Table
-- Date: July 10, 2026
-- Purpose: Create separate table for exception comments with edit/delete capabilities

-- Create the exception_comments table
CREATE TABLE IF NOT EXISTS exception_comments (
    id VARCHAR(36) PRIMARY KEY,
    exception_id VARCHAR(50) NOT NULL,
    comment_text TEXT NOT NULL,
    commented_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL,
    is_edited BOOLEAN NOT NULL DEFAULT FALSE,

    -- Foreign key constraint
    CONSTRAINT fk_exception_comments_exception
        FOREIGN KEY (exception_id)
        REFERENCES reconciliation_exceptions(id)
        ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_exception_comments_exception_id
    ON exception_comments(exception_id);

CREATE INDEX IF NOT EXISTS idx_exception_comments_created_at
    ON exception_comments(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_exception_comments_commented_by
    ON exception_comments(commented_by);

-- Optional: Migrate existing comments from resolutionNotes to new table
-- This is commented out by default - uncomment if you want to migrate existing data
/*
INSERT INTO exception_comments (id, exception_id, comment_text, commented_by, created_at, is_edited)
SELECT
    UUID() as id,
    id as exception_id,
    TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(line_value, ':', 2), ':', -1)) as comment_text,
    TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(line_value, ']', 1), '[', -1)) as commented_by,
    STR_TO_DATE(TRIM(SUBSTRING_INDEX(line_value, ']', 1)), '[%Y-%m-%d %H:%i') as created_at,
    false as is_edited
FROM (
    SELECT
        id,
        SUBSTRING_INDEX(SUBSTRING_INDEX(resolution_notes, '\n', numbers.n), '\n', -1) as line_value
    FROM reconciliation_exceptions
    CROSS JOIN (
        SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
        UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
    ) numbers
    WHERE resolution_notes IS NOT NULL
        AND CHAR_LENGTH(resolution_notes) - CHAR_LENGTH(REPLACE(resolution_notes, '\n', '')) >= numbers.n - 1
) parsed_comments
WHERE line_value != '';
*/

-- Grant permissions (adjust user as needed)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON exception_comments TO 'reconiq_user'@'%';

COMMIT;

-- Verification queries
-- SELECT * FROM exception_comments ORDER BY created_at DESC LIMIT 10;
-- SELECT exception_id, COUNT(*) as comment_count FROM exception_comments GROUP BY exception_id;

