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


INSERT INTO subjects (code, title, description, year_level, created_at, updated_at)
SELECT * FROM (
  -- ==========================================================
  -- FIRST YEAR (1st & 2nd Semester)
  -- ==========================================================
  SELECT 'GEC-TCW' AS code, 'The Contemporary World' AS title, '1st Year, 1st Semester - The Contemporary World (3.00 units)' AS description, 'FIRST_YEAR' AS year_level, NOW() AS created_at, NOW() AS updated_at
  UNION ALL SELECT 'GEC-AA', 'Art Appreciation', '1st Year, 1st Semester - Art Appreciation (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEC-US', 'Understanding the Self', '1st Year, 1st Semester - Understanding the Self (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 111/ED-FC1', 'Child and Adolescent Learner & Learning Principles', '1st Year, 1st Semester - The Child and Adolescent Learner and Learning Principles (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 112/ED-FC2', 'The Teaching Profession', '1st Year, 1st Semester - The Teaching Profession (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 111', 'Introduction to Industrial Arts Part 1', '1st Year, 1st Semester - Introduction to Industrial Arts Part 1 (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 112', 'Home Economics Literacy', '1st Year, 1st Semester - Home Economics Literacy (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 113', 'Introduction to ICT Specializations 1', '1st Year, 1st Semester - Introduction to ICT Specializations 1 (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'PE 1', 'Physical Education 1', '1st Year, 1st Semester - Physical Education 1 (2.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'NSTP 1', 'National Service Training Program 1', '1st Year, 1st Semester - National Service Training Program 1 (3.00 units)', 'FIRST_YEAR', NOW(), NOW()

  UNION ALL SELECT 'GEC-LWR', 'Life and Works of Rizal', '1st Year, 2nd Semester - Life and Works of Rizal (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEC-MMW', 'Mathematics in the Modern World', '1st Year, 2nd Semester - Mathematics in the Modern World (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEC-E', 'Ethics', '1st Year, 2nd Semester - Ethics (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 123/ED-PCK 1', 'Facilitating Learner-Centered Teaching', '1st Year, 2nd Semester - Facilitating Learner-Centered Teaching: The Learner-Centered Approaches with Emphasis on Trainers Methodology I (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 124/ED-FC 3', 'Foundation of Special and Inclusive Education', '1st Year, 2nd Semester - Foundation of Special and Inclusive Education (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 124', 'Introduction to Industrial Arts Part II', '1st Year, 2nd Semester - Introduction to Industrial Arts Part II (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 125', 'Family and Consumer Life Skills', '1st Year, 2nd Semester - Family and Consumer Life Skills (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 126', 'Introduction to ICT Specializations 2', '1st Year, 2nd Semester - Introduction to ICT Specializations 2 (3.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'PE 2', 'Physical Education 2', '1st Year, 2nd Semester - Physical Education 2 (2.00 units)', 'FIRST_YEAR', NOW(), NOW()
  UNION ALL SELECT 'NSTP 2', 'National Service Training Program 2', '1st Year, 2nd Semester - National Service Training Program 2 (3.00 units)', 'FIRST_YEAR', NOW(), NOW()

  -- ==========================================================
  -- SECOND YEAR (1st & 2nd Semester)
  -- ==========================================================
  UNION ALL SELECT 'GEC-PC', 'Purposive Communication', '2nd Year, 1st Semester - Purposive Communication (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEC-STS', 'Science, Technology and Society', '2nd Year, 1st Semester - Science, Technology and Society (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEE-KKF', 'Kontekstwalisadong Komunikasyon sa Filipino', '2nd Year, 1st Semester - Kontekstwalisadong Komunikasyon sa Filipino (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEE-PPC', 'Philippine Popular Culture', '2nd Year, 1st Semester - Philippine Popular Culture (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 215/ED-PCK 2', 'Technology for Teaching and Learning 1', '2nd Year, 1st Semester - Technology for Teaching and Learning 1 (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 216/ED-PCK 3', 'Assessment in Learning 1', '2nd Year, 1st Semester - Assessment in Learning 1 (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 217', 'Agri-Fishery Part I', '2nd Year, 1st Semester - Agri-Fishery Part I (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 218', 'Entrepreneurship', '2nd Year, 1st Semester - Entrepreneurship (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'TD 1', 'Intro to Design and Fundamental Sketching', '2nd Year, 1st Semester - Intro to Design and Fundamental Sketching (1.00 unit)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'PATHFIT 3', 'Physical Activities Towards Health and Fitness 3', '2nd Year, 1st Semester - Physical Activities Towards Health and Fitness 3: Dance/Sports/Martial Arts/Group Exercise (2.00 units)', 'SECOND_YEAR', NOW(), NOW()

  UNION ALL SELECT 'GEC-RPH', 'Readings in Philippine History', '2nd Year, 2nd Semester - Readings in Philippine History (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEE-GSPS', 'Gender and Society with Peace Studies', '2nd Year, 2nd Semester - Gender and Society with Peace Studies (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 227/ED-PCK4', 'Assessment in Learning 2 (TM I & II)', '2nd Year, 2nd Semester - Assessment in Learning 2 with Emphasis on Trainers Methodology I & II (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 228/ED-FC4', 'Teacher & Community, School Culture & Leadership', '2nd Year, 2nd Semester - The Teacher and the Community, School Culture and Organizational Leadership (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 229', 'Agri-Fishery Part II', '2nd Year, 2nd Semester - Agri-Fishery Part II (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 221', 'Illustration: Drawing Tools and Animation', '2nd Year, 2nd Semester - Illustration: Drawing Tools and Animation (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 222', 'Illustration: Drawing Concepts and Strategies', '2nd Year, 2nd Semester - Illustration: Drawing Concepts and Strategies (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 223', 'Illustration: Troubleshooting Techniques', '2nd Year, 2nd Semester - Illustration: Troubleshooting Techniques (3.00 units)', 'SECOND_YEAR', NOW(), NOW()
  UNION ALL SELECT 'PATHFIT 4', 'Physical Activities Towards Health and Fitness 4', '2nd Year, 2nd Semester - Physical Activities Towards Health and Fitness 4: Dance/Sports/Martial Arts/Group Exercise (2.00 units)', 'SECOND_YEAR', NOW(), NOW()

  -- ==========================================================
  -- THIRD YEAR (1st & 2nd Semester)
  -- ==========================================================
  UNION ALL SELECT 'GEE-LD', 'Literatures for Development', '3rd Year, 1st Semester - Literatures for Development (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEE-FE', 'Functional English', '3rd Year, 1st Semester - Functional English (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'GEE-LIE', 'Living in the IT Era', '3rd Year, 1st Semester - Living in the IT Era (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 319/ED-PCK5', 'Curriculum Development & Evaluation (TM II)', '3rd Year, 1st Semester - Curriculum Development and Evaluation with Emphasis on Trainers Methodology II (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 3110/ED-PCK6', 'Building & Enhancing New Literacies in Curriculum', '3rd Year, 1st Semester - Building and Enhancing New Literacies Across the Curriculum with Emphasis on the 21st Century Skills (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-TEC 3110', 'Technology for Teaching and Learning 2', '3rd Year, 1st Semester - Technology for Teaching and Learning 2 (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 314', '2D Animation: Key Drawings', '3rd Year, 1st Semester - 2D Animation: Key Drawings (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 315', '2D Animation: 2D Digital Animation', '3rd Year, 1st Semester - 2D Animation: 2D Digital Animation (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 316', '2D Animation: Authoring Tools', '3rd Year, 1st Semester - 2D Animation: Authoring Tools (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 317', 'Web Site Development: Website Creation', '3rd Year, 1st Semester - Web Site Development: Website Creation (3.00 units)', 'THIRD_YEAR', NOW(), NOW()

  UNION ALL SELECT 'BTLED-ICT 328', 'Web Site Development: Internet Marketing', '3rd Year, 2nd Semester - Web Site Development: Internet Marketing (5.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 329', 'Web Site Development: Author Wares', '3rd Year, 2nd Semester - Web Site Development: Author Wares (5.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 3210', 'Digital Media Production: Video Production', '3rd Year, 2nd Semester - Digital Media Production: Video Production (5.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 3211', 'Digital Media Production: Audio Production', '3rd Year, 2nd Semester - Digital Media Production: Audio Production (5.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'BTLED-ICT 3212', 'Digital Media Production: Print Production', '3rd Year, 2nd Semester - Digital Media Production: Print Production (5.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'RES 1', 'Technology Research 1 (Methods of Research)', '3rd Year, 2nd Semester - Technology Research 1 (Methods of Research) (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
  UNION ALL SELECT 'ED 3212/ED-LE 1', 'Learning Enhancement 1', '3rd Year, 2nd Semester - Learning Enhancement 1 (3.00 units)', 'THIRD_YEAR', NOW(), NOW()
) AS tmp
WHERE NOT EXISTS (
  SELECT 1 FROM subjects s WHERE s.code = tmp.code
);