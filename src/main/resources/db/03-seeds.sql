-- Development seed data. UUIDv7-shaped strings : the first 12 hex are the
-- (fixed) timestamp segment, the trailing block encodes the entity type
-- (71xx = users, 72xx = boards, 73xx = task_types, 74xx = columns,
--  75xx = tasks, 76xx = comments, 77xx = attachments, 78xx = payments)
-- and the ordinal for readability while debugging.

-- ============================================================
-- USERS
-- ============================================================
INSERT INTO users (id, username, email, password_hash)
VALUES
    ('018f45a0-0001-7c3a-8692-710000000001', 'faroe', 'faroe@mail.com', '$2a$12$2WCVBoYUejMGGLN4RikHiuqMFfr.hJAR52q2qdyC9OJp48OqR1RvC'),
    ('018f45a0-0002-7c3a-8692-710000000002', 'bob', 'bob@okina.dev', 'hash2'),
    ('018f45a0-0003-7c3a-8692-710000000003', 'charlie', 'charlie@okina.dev', 'hash3'),
    ('018f45a0-0004-7c3a-8692-710000000004', 'diane', 'diane@okina.dev', 'hash4'),
    ('018f45a0-0005-7c3a-8692-710000000005', 'ethan', 'ethan@okina.dev', 'hash5');

-- ============================================================
-- BOARD 1 : "Okina SaaS Roadmap" - owned by faroe, full content
-- ============================================================
INSERT INTO boards (id, title, color) VALUES
    ('018f45a0-0001-7c3a-8692-720000000001', 'Okina SaaS Roadmap', '#4CAF50');

INSERT INTO payments (id, provider_intent_id, amount, currency, status, subject_type, subject_id, subject_payload) VALUES
    ('018f45a0-0001-7c3a-8692-780000000001', 'pi_seed_okina', 500, 'EUR', 'PROCESSED', 'BOARD', '018f45a0-0001-7c3a-8692-720000000001', '{"title":"Okina SaaS Roadmap","color":"#4CAF50"}');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0001-7c3a-8692-720000000001', 'OWNER'),
    ('018f45a0-0002-7c3a-8692-710000000002', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER'),
    ('018f45a0-0003-7c3a-8692-710000000003', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER'),
    ('018f45a0-0004-7c3a-8692-710000000004', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER');

INSERT INTO task_types (id, label, color, board_id) VALUES
    ('018f45a0-0001-7c3a-8692-730000000001', 'Feature',     '#4CAF50', '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0002-7c3a-8692-730000000002', 'Bug',         '#F44336', '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0003-7c3a-8692-730000000003', 'Improvement', '#2196F3', '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0004-7c3a-8692-730000000004', 'Tech Debt',   '#FF9800', '018f45a0-0001-7c3a-8692-720000000001');

INSERT INTO `columns` (id, label, color, position, board_id) VALUES
    ('018f45a0-0001-7c3a-8692-740000000001', 'Todo',        '#9E9E9E', 1, '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0002-7c3a-8692-740000000002', 'In Progress', '#2196F3', 2, '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0003-7c3a-8692-740000000003', 'Review',      '#FF9800', 3, '018f45a0-0001-7c3a-8692-720000000001'),
    ('018f45a0-0004-7c3a-8692-740000000004', 'Done',        '#4CAF50', 4, '018f45a0-0001-7c3a-8692-720000000001');

INSERT INTO tasks
(id, title, content, priority, position, board_id, task_type_id, column_id, assignee_id)
VALUES
(
    '018f45a0-0001-7c3a-8692-750000000001',
    'Concevoir système de notifications',
    '# 🔔 Notifications...',
    'MEDIUM', 1, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0001-7c3a-8692-730000000001', '018f45a0-0001-7c3a-8692-740000000001', '018f45a0-0004-7c3a-8692-710000000004'
),
(
    '018f45a0-0002-7c3a-8692-750000000002',
    'Créer endpoint API boards',
    '# 🌐 API Boards...',
    'HIGH', 2, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0001-7c3a-8692-730000000001', '018f45a0-0001-7c3a-8692-740000000001', '018f45a0-0002-7c3a-8692-710000000002'
),
(
    '018f45a0-0003-7c3a-8692-750000000003',
    'Implémenter drag and drop',
    '#  🧩 Drag and Drop...',
    'HIGH', 1, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0003-7c3a-8692-730000000003', '018f45a0-0002-7c3a-8692-740000000002', '018f45a0-0003-7c3a-8692-710000000003'
),
(
    '018f45a0-0004-7c3a-8692-750000000004',
    'Corriger bug duplication tâches',
    '# 🐛 Bug duplication...',
    'HIGH', 2, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0002-7c3a-8692-730000000002', '018f45a0-0002-7c3a-8692-740000000002', '018f45a0-0003-7c3a-8692-710000000003'
),
(
    '018f45a0-0005-7c3a-8692-750000000005',
    'Ajouter pièces jointes',
    '# 📎 Attachments...',
    'MEDIUM', 1, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0001-7c3a-8692-730000000001', '018f45a0-0003-7c3a-8692-740000000003', '018f45a0-0001-7c3a-8692-710000000001'
),
(
    '018f45a0-0006-7c3a-8692-750000000006',
    'Mettre en place authentification',
    '# 🔐 Authentification...',
    'HIGH', 1, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0001-7c3a-8692-730000000001', '018f45a0-0004-7c3a-8692-740000000004', '018f45a0-0001-7c3a-8692-710000000001'
),
(
    '018f45a0-0007-7c3a-8692-750000000007',
    'Créer schéma base de données',
    '# 🧱 Database...',
    'HIGH', 2, '018f45a0-0001-7c3a-8692-720000000001', '018f45a0-0004-7c3a-8692-730000000004', '018f45a0-0004-7c3a-8692-740000000004', '018f45a0-0002-7c3a-8692-710000000002'
);

INSERT INTO comments (id, content, author_id, task_id) VALUES
    ('018f45a0-0001-7c3a-8692-760000000001', 'Redis is better...', '018f45a0-0002-7c3a-8692-710000000002', '018f45a0-0001-7c3a-8692-750000000001'),
    ('018f45a0-0002-7c3a-8692-760000000002', 'Agreed...', '018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0001-7c3a-8692-750000000001');

INSERT INTO attachments (id, filepath, uploaded_by_id, related_task_id, related_comment_id) VALUES
    ('018f45a0-0001-7c3a-8692-770000000001', 'uploads/specs.pdf', '018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0001-7c3a-8692-750000000001', NULL);

-- ============================================================
-- ADDITIONAL BOARDS (membership variations for 403 / dashboard tests)
-- Board 2 : faroe is NOT a member  -> 403 expected
-- Board 3 / 4 : faroe is OWNER     -> visible on dashboard
-- ============================================================
INSERT INTO boards (id, title, color) VALUES
    ('018f45a0-0002-7c3a-8692-720000000002', 'Refonte UI Mobile',     '#2196F3'),
    ('018f45a0-0003-7c3a-8692-720000000003', 'Beta Testing Pipeline', '#F44336'),
    ('018f45a0-0004-7c3a-8692-720000000004', 'Marketing Q3',          '#FF9800');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
    ('018f45a0-0002-7c3a-8692-710000000002', '018f45a0-0002-7c3a-8692-720000000002', 'OWNER'),
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0003-7c3a-8692-720000000003', 'OWNER'),
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0004-7c3a-8692-720000000004', 'OWNER');

INSERT INTO task_types (id, label, color, board_id) VALUES
    -- Board 2 : Refonte UI Mobile
    ('018f45a0-0005-7c3a-8692-730000000005', 'Feature', '#4CAF50', '018f45a0-0002-7c3a-8692-720000000002'),
    ('018f45a0-0006-7c3a-8692-730000000006', 'Bug',     '#F44336', '018f45a0-0002-7c3a-8692-720000000002'),
    -- Board 3 : Beta Testing Pipeline
    ('018f45a0-0007-7c3a-8692-730000000007', 'Test',    '#9C27B0', '018f45a0-0003-7c3a-8692-720000000003'),
    ('018f45a0-0008-7c3a-8692-730000000008', 'Bug',     '#F44336', '018f45a0-0003-7c3a-8692-720000000003'),
    -- Board 4 : Marketing Q3
    ('018f45a0-0009-7c3a-8692-730000000009', 'Idea',    '#2196F3', '018f45a0-0004-7c3a-8692-720000000004'),
    ('018f45a0-000a-7c3a-8692-73000000000a', 'Campaign','#FF9800', '018f45a0-0004-7c3a-8692-720000000004');

INSERT INTO `columns` (id, label, color, position, board_id) VALUES
    -- Board 2 : Refonte UI Mobile
    ('018f45a0-0005-7c3a-8692-740000000005', 'Todo',        '#9E9E9E', 1, '018f45a0-0002-7c3a-8692-720000000002'),
    ('018f45a0-0006-7c3a-8692-740000000006', 'In Progress', '#2196F3', 2, '018f45a0-0002-7c3a-8692-720000000002'),
    -- Board 3 : Beta Testing Pipeline
    ('018f45a0-0007-7c3a-8692-740000000007', 'Backlog',     '#9E9E9E', 1, '018f45a0-0003-7c3a-8692-720000000003'),
    ('018f45a0-0008-7c3a-8692-740000000008', 'Testing',     '#9C27B0', 2, '018f45a0-0003-7c3a-8692-720000000003'),
    -- Board 4 : Marketing Q3
    ('018f45a0-0009-7c3a-8692-740000000009', 'Brainstorm',  '#9E9E9E', 1, '018f45a0-0004-7c3a-8692-720000000004'),
    ('018f45a0-000a-7c3a-8692-74000000000a', 'Planned',     '#2196F3', 2, '018f45a0-0004-7c3a-8692-720000000004');
