-- Demo data for ict-learning-hub. Run after the Spring Boot application has
-- created/updated the tables (spring.jpa.hibernate.ddl-auto=update).
-- Safe to re-run: users/subjects are upserted; related rows are looked up
-- by their seed labels before inserting. No existing rows are deleted.

USE `ict-learning-hub`;
START TRANSACTION;

-- Accounts use the BCrypt hash for the demo password: password
INSERT INTO users
    (full_name, student_id, email, password, year_level, role, is_verified,
     token_version, profile_picture_url, created_at, updated_at)
VALUES
    ('ICT Hub Administrator', NULL, 'admin@example.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
     'THIRD_YEAR', 'ADMIN', TRUE, 0, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);
SET @admin_id = LAST_INSERT_ID();

INSERT INTO users
    (full_name, student_id, email, password, year_level, role, is_verified,
     token_version, profile_picture_url, created_at, updated_at)
VALUES
    ('Alex Santos', 'DEMO-2026-001', 'alex@example.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
     'FIRST_YEAR', 'STUDENT', TRUE, 0, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);
SET @alex_id = LAST_INSERT_ID();

INSERT INTO users
    (full_name, student_id, email, password, year_level, role, is_verified,
     token_version, profile_picture_url, created_at, updated_at)
VALUES
    ('Jamie Reyes', 'DEMO-2026-002', 'jamie@example.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
     'SECOND_YEAR', 'STUDENT', TRUE, 0, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);
SET @jamie_id = LAST_INSERT_ID();

-- Subjects
INSERT INTO subjects (code, title, description, year_level, created_at, updated_at)
VALUES ('ICT101', 'Introduction to Information Technology',
        'Core concepts in computer systems, networks, and digital citizenship.',
        'FIRST_YEAR', NOW(), NOW())
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);
SET @ict101_id = LAST_INSERT_ID();

INSERT INTO subjects (code, title, description, year_level, created_at, updated_at)
VALUES ('ICT202', 'Database Fundamentals',
        'Relational data modeling, SQL, and database application concepts.',
        'SECOND_YEAR', NOW(), NOW())
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);
SET @ict202_id = LAST_INSERT_ID();

-- Learning materials
INSERT INTO learning_materials
    (subject_id, title, content_body, file_url, allow_download, order_index, created_at, updated_at)
SELECT @ict101_id, 'Computer Systems Overview',
       'An introduction to hardware, software, operating systems, and how they work together.',
       'https://example.com/ict101/computer-systems.pdf', TRUE, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM learning_materials WHERE subject_id = @ict101_id AND title = 'Computer Systems Overview'
);
SET @systems_material_id = (
    SELECT id FROM learning_materials WHERE subject_id = @ict101_id AND title = 'Computer Systems Overview' LIMIT 1
);

INSERT INTO learning_materials
    (subject_id, title, content_body, file_url, allow_download, order_index, created_at, updated_at)
SELECT @ict101_id, 'Introduction to Computer Networks',
       'An overview of network types, common equipment, addressing, and basic network safety.',
       'https://example.com/ict101/networks.pdf', FALSE, 2, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM learning_materials WHERE subject_id = @ict101_id AND title = 'Introduction to Computer Networks'
);
SET @networks_material_id = (
    SELECT id FROM learning_materials WHERE subject_id = @ict101_id AND title = 'Introduction to Computer Networks' LIMIT 1
);

INSERT INTO learning_materials
    (subject_id, title, content_body, file_url, allow_download, order_index, created_at, updated_at)
SELECT @ict202_id, 'Relational Database Concepts',
       'Learn tables, rows, keys, relationships, and normalization using a small example schema.',
       'https://example.com/ict202/relational-databases.pdf', TRUE, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM learning_materials WHERE subject_id = @ict202_id AND title = 'Relational Database Concepts'
);
SET @database_material_id = (
    SELECT id FROM learning_materials WHERE subject_id = @ict202_id AND title = 'Relational Database Concepts' LIMIT 1
);

-- Student progress and bookmarks
INSERT INTO student_progress
    (user_id, lm_id, last_position, last_accessed_at, completed_at, created_at, update_at)
SELECT @alex_id, @systems_material_id, 8, NOW(), NOW(), NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM student_progress WHERE user_id = @alex_id AND lm_id = @systems_material_id
);

INSERT INTO student_progress
    (user_id, lm_id, last_position, last_accessed_at, completed_at, created_at, update_at)
SELECT @alex_id, @networks_material_id, 3, NOW(), NULL, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM student_progress WHERE user_id = @alex_id AND lm_id = @networks_material_id
);

INSERT INTO bookmark (user_id, lm_id, created_at)
SELECT @alex_id, @database_material_id, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM bookmark WHERE user_id = @alex_id AND lm_id = @database_material_id
);

-- Quiz, questions, and answer options
INSERT INTO quiz
    (subject_id, learning_material_id, title, description, passing_percentage,
     published, created_at, updated_at)
SELECT @ict101_id, @systems_material_id, 'Computer Systems Check',
       'A short check on the basic parts of a computer system.', 70, TRUE, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM quiz WHERE subject_id = @ict101_id AND title = 'Computer Systems Check'
);
SET @quiz_id = (
    SELECT id FROM quiz WHERE subject_id = @ict101_id AND title = 'Computer Systems Check' LIMIT 1
);

INSERT INTO quiz_questions (quiz_id, question_text, explanation, order_index, points, active)
SELECT @quiz_id, 'Which component executes program instructions?',
       'The CPU processes instructions and coordinates operations.', 1, 1, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_questions WHERE quiz_id = @quiz_id AND order_index = 1
);
SET @question1_id = (SELECT id FROM quiz_questions WHERE quiz_id = @quiz_id AND order_index = 1 LIMIT 1);

INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question1_id, 'Central processing unit (CPU)', TRUE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question1_id AND option_text = 'Central processing unit (CPU)'
);
SET @question1_correct_id = (
    SELECT id FROM quiz_options WHERE question_id = @question1_id AND option_text = 'Central processing unit (CPU)' LIMIT 1
);
INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question1_id, 'Monitor', FALSE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question1_id AND option_text = 'Monitor'
);
INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question1_id, 'Keyboard', FALSE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question1_id AND option_text = 'Keyboard'
);

INSERT INTO quiz_questions (quiz_id, question_text, explanation, order_index, points, active)
SELECT @quiz_id, 'Which type of memory is usually volatile?',
       'RAM is volatile, so its contents are lost when power is removed.', 2, 1, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_questions WHERE quiz_id = @quiz_id AND order_index = 2
);
SET @question2_id = (SELECT id FROM quiz_questions WHERE quiz_id = @quiz_id AND order_index = 2 LIMIT 1);

INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question2_id, 'RAM', TRUE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question2_id AND option_text = 'RAM'
);
INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question2_id, 'SSD', FALSE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question2_id AND option_text = 'SSD'
);
INSERT INTO quiz_options (question_id, option_text, correct, active)
SELECT @question2_id, 'ROM', FALSE, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_options WHERE question_id = @question2_id AND option_text = 'ROM'
);

-- A sample submitted attempt and its answer snapshot
INSERT INTO quiz_attempt
    (user_id, quiz_id, score, total_points, percentage, passed, attempt_number, submitted_at)
SELECT @alex_id, @quiz_id, 1, 2, 50.0, FALSE, 1, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_attempt WHERE user_id = @alex_id AND quiz_id = @quiz_id AND attempt_number = 1
);
SET @attempt_id = (
    SELECT id FROM quiz_attempt WHERE user_id = @alex_id AND quiz_id = @quiz_id AND attempt_number = 1 LIMIT 1
);

INSERT INTO quiz_attempt_answers
    (attempt_id, question_id, selected_option_id, question_text_snapshot,
     selected_option_text_snapshot, correct_option_text_snapshot, explanation_snapshot,
     points_earned, correct)
SELECT @attempt_id, @question1_id, @question1_correct_id,
       'Which component executes program instructions?', 'Central processing unit (CPU)',
       'Central processing unit (CPU)', 'The CPU processes instructions and coordinates operations.', 1, TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM quiz_attempt_answers WHERE attempt_id = @attempt_id AND question_id = @question1_id
);

-- Announcement
INSERT INTO announcements
    (title, content, target_year_level, pinned, active, created_by, created_at, updated_at)
SELECT 'Welcome to ICT Learning Hub',
       'Explore your learning materials, track progress, and take quizzes. Contact your instructor if you need help.',
       NULL, TRUE, TRUE, @admin_id, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM announcements WHERE title = 'Welcome to ICT Learning Hub' AND created_by = @admin_id
);

-- Personal and shared notes with a comment, reaction, and report
INSERT INTO personal_note (user_id, subject_id, title, content, created_at, updated_at)
SELECT @alex_id, @ict101_id, 'Computer system revision',
       'Review the roles of the CPU, RAM, storage, and input/output devices.', NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM personal_note WHERE user_id = @alex_id AND subject_id = @ict101_id AND title = 'Computer system revision'
);

INSERT INTO shared_note (author_id, subject_id, title, content, hidden, created_at, updated_at)
SELECT @alex_id, @ict101_id, 'Quick guide: computer components',
       'CPU: processes instructions. RAM: temporary working memory. Storage: keeps data when the computer is off.',
       FALSE, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM shared_note WHERE author_id = @alex_id AND subject_id = @ict101_id
      AND title = 'Quick guide: computer components'
);
SET @shared_note_id = (
    SELECT id FROM shared_note WHERE author_id = @alex_id AND subject_id = @ict101_id
      AND title = 'Quick guide: computer components' LIMIT 1
);

INSERT INTO shared_note_comment (shared_note_id, author_id, content, created_at, updated_at)
SELECT @shared_note_id, @jamie_id, 'This summary made the differences easy to remember. Thanks!', NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM shared_note_comment WHERE shared_note_id = @shared_note_id AND author_id = @jamie_id
      AND content = 'This summary made the differences easy to remember. Thanks!'
);

INSERT INTO shared_note_reaction (shared_note_id, user_id, type, created_at)
SELECT @shared_note_id, @jamie_id, 'HELPFUL', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM shared_note_reaction WHERE shared_note_id = @shared_note_id AND user_id = @jamie_id
);

INSERT INTO shared_note_report
    (shared_note_id, reporter_id, reason, status, moderator_notes, reviewed_by, created_at, reviewed_at)
SELECT @shared_note_id, @jamie_id, 'Seed example report for testing moderation.',
       'PENDING', NULL, NULL, NOW(), NULL
WHERE NOT EXISTS (
    SELECT 1 FROM shared_note_report WHERE shared_note_id = @shared_note_id
      AND reporter_id = @jamie_id AND reason = 'Seed example report for testing moderation.'
);

-- Direct messages and notification
INSERT INTO message (sender_id, recipient_id, content, is_read, sent_at)
SELECT @alex_id, @jamie_id, 'Hi Jamie, I shared a quick guide to the computer components.', FALSE, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM message WHERE sender_id = @alex_id AND recipient_id = @jamie_id
      AND content = 'Hi Jamie, I shared a quick guide to the computer components.'
);

INSERT INTO notification (recipient_id, type, title, message, is_read, created_at)
SELECT @jamie_id, 'NEW_MESSAGE', 'New message',
       'Alex Santos sent you a message.', FALSE, NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM notification WHERE recipient_id = @jamie_id AND type = 'NEW_MESSAGE'
      AND title = 'New message' AND message = 'Alex Santos sent you a message.'
);

COMMIT;

-- Verification query: review the sample account and primary content counts.
SELECT 'users' AS seeded_table, COUNT(*) AS row_count FROM users
WHERE email IN ('admin@example.test', 'alex@example.test', 'jamie@example.test')
UNION ALL
SELECT 'subjects', COUNT(*) FROM subjects WHERE code IN ('ICT101', 'ICT202')
UNION ALL
SELECT 'learning_materials', COUNT(*) FROM learning_materials
WHERE title IN ('Computer Systems Overview', 'Introduction to Computer Networks', 'Relational Database Concepts');
