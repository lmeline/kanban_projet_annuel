DROP VIEW IF EXISTS v_user_details;
DROP VIEW IF EXISTS list_tasks;
DROP VIEW IF EXISTS v_board_aggregate;
DROP VIEW IF EXISTS v_task_aggregate;
DROP VIEW IF EXISTS list_boards;
DROP VIEW IF EXISTS task_details;
DROP VIEW IF EXISTS board_details;
DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS boards_members;
DROP TABLE IF EXISTS columns;
DROP TABLE IF EXISTS task_types;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS boards;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(70) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE boards (
    id UUID PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    color CHAR(7) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_activity_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    provider_intent_id VARCHAR(255) UNIQUE NOT NULL,
    amount BIGINT NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    subject_type VARCHAR(30) NOT NULL,
    subject_id UUID,
    subject_payload TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task_types (
    id UUID PRIMARY KEY,
    label VARCHAR(20) NOT NULL,
    color CHAR(7) NOT NULL,
    board_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    UNIQUE(label, board_id),
    UNIQUE(color, board_id)
);

CREATE TABLE `columns` (
    id UUID PRIMARY KEY,
    label VARCHAR(50) NOT NULL,
    color CHAR(7) NOT NULL,
    position INTEGER NOT NULL,
    board_id UUID NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    UNIQUE (label, board_id),
    UNIQUE (color, board_id)
);

CREATE TABLE boards_members (
    user_id UUID,
    board_id UUID,
    board_role ENUM('OWNER', 'MEMBER'),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    PRIMARY KEY(board_id, user_id)
);

CREATE TABLE tasks (
    id UUID PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    `priority` ENUM('LOW', 'MEDIUM', 'HIGH'),
    position INTEGER NOT NULL,
    board_id UUID NOT NULL,
    task_type_id UUID NOT NULL,
    column_id UUID NOT NULL,
    assignee_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_activity_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(title, board_id),
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE RESTRICT,
    FOREIGN KEY (column_id) REFERENCES `columns`(id) ON DELETE RESTRICT,
    FOREIGN KEY (task_type_id) REFERENCES task_types(id) ON DELETE RESTRICT,
    FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE comments (
    id UUID PRIMARY KEY,
    content TEXT NOT NULL,
    author_id UUID,
    task_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (task_id) REFERENCES tasks(id)
);

CREATE TABLE attachments (
    id UUID PRIMARY KEY,
    filepath TEXT NOT NULL,
    uploaded_by_id UUID,
    related_task_id UUID,
    related_comment_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (related_task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (related_comment_id) REFERENCES comments(id) ON DELETE CASCADE
);

--------------
--VIEWS
--------------
CREATE VIEW board_details AS
SELECT
    b.id,
    b.title,
    b.color,
    b.last_activity_at,
    b.last_modified_at,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(
                KEY 'id' VALUE ul.id,
                KEY 'username' VALUE ul.username,
                KEY 'email' VALUE ul.email,
                KEY 'role' VALUE bm.board_role
                             ))
        FROM boards_members bm
                 JOIN users ul ON bm.user_id = ul.id
        WHERE bm.board_id = b.id
    ) as members,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(
                KEY 'id' VALUE c.id,
                KEY 'label' VALUE c.label,
                KEY 'color' VALUE c.color,
                KEY 'position' VALUE c.position
                             ) ORDER BY c.position)
        FROM columns c
        WHERE c.board_id = b.id
    ) as columns,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(
                KEY 'id' VALUE tt.id,
                KEY 'label' VALUE tt.label,
                KEY 'color' VALUE tt.color
                             ))
        FROM task_types tt
        WHERE tt.board_id = b.id
    ) as task_types
FROM boards b;

CREATE VIEW list_boards AS (
   SELECT
       b.id,
       b.title,
       b.color,
       b.last_activity_at,
       b.last_modified_at,
       (
           SELECT COUNT(t.id)
           FROM tasks t
           WHERE t.board_id = b.id
       ) as tasks_count,
       JSON_ARRAYAGG(
           JSON_OBJECT(
               KEY 'id' VALUE bm.user_id,
               KEY 'username' VALUE u.username,
               KEY 'email' VALUE u.email,
               KEY 'role' VALUE bm.board_role
           )
       ) as members
   FROM boards b
        JOIN boards_members bm ON b.id = bm.board_id
        JOIN users u ON bm.user_id = u.id
   GROUP BY b.id, b.title, b.color, b.last_activity_at, b.last_modified_at
);

CREATE VIEW list_tasks AS (
  SELECT
      t.id,
      t.title,
      t.priority,
      t.position,
      t.last_activity_at,
      t.last_modified_at,
      t.board_id,
      t.column_id,
      JSON_OBJECT(
              KEY 'id' VALUE tt.id,
              KEY 'label' VALUE tt.label,
              KEY 'color' VALUE tt.color
      ) as task_type,
      JSON_OBJECT(
              KEY 'id' VALUE u.id,
              KEY 'username' VALUE u.username,
              KEY 'email' VALUE u.email
      ) as assignee
  FROM tasks t
    JOIN task_types tt ON t.task_type_id = tt.id
    LEFT JOIN users u ON u.id = t.assignee_id
);

CREATE VIEW task_details AS
SELECT
    t.id,
    t.title,
    t.content,
    t.priority,
    t.board_id,
    t.position,
    t.last_activity_at,
    t.last_modified_at,
    JSON_OBJECT(KEY 'id' VALUE c.id, KEY 'label' VALUE c.label, KEY 'position' VALUE c.position) as parent_column,
    JSON_OBJECT(KEY 'id' VALUE ta.id, KEY 'username' VALUE ta.username, KEY 'email' VALUE ta.email) as assignee,
    JSON_OBJECT(KEY 'id' VALUE tt.id, KEY 'label' VALUE tt.label, KEY 'color' VALUE tt.color) as task_type,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'id' VALUE tat.id, KEY 'filepath' VALUE tat.filepath))
        FROM attachments tat
        WHERE tat.related_task_id = t.id
    ) as attachments,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id' VALUE cm.id,
                           KEY 'content' VALUE cm.content,
                           KEY 'author_id' VALUE ca.id,
                           KEY 'author_username' VALUE ca.username,
                           KEY 'author_email' VALUE ca.email,
                           KEY 'attachments' VALUE (
                    SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'id' VALUE cat.id, KEY 'filepath' VALUE cat.filepath))
                    FROM attachments cat
                    WHERE cat.related_comment_id = cm.id
                )
            )
               )
        FROM comments cm
                 JOIN users ca ON cm.author_id = ca.id
        WHERE cm.task_id = t.id
    ) as comments
FROM tasks t
         LEFT JOIN users ta ON t.assignee_id = ta.id
         JOIN task_types tt ON t.task_type_id = tt.id
         JOIN columns c ON t.column_id = c.id;

CREATE VIEW v_board_aggregate AS
SELECT
    b.id,
    b.title,
    b.color,
    b.created_at,
    b.last_modified_at,
    b.last_activity_at,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'user_id' VALUE bm.user_id, KEY 'role' VALUE bm.board_role))
        FROM boards_members bm
        WHERE bm.board_id = b.id
    ) as members,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'id' VALUE c.id, KEY 'label' VALUE c.label, KEY 'color' VALUE c.color, KEY 'position' VALUE c.position) ORDER BY c.position)
        FROM columns c
        WHERE c.board_id = b.id
    ) as columns,
    (
        SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'id' VALUE tt.id, KEY 'label' VALUE tt.label, KEY 'color' VALUE tt.color))
        FROM task_types tt
        WHERE tt.board_id = b.id
    ) as task_types
FROM boards b;

CREATE VIEW v_task_aggregate AS
SELECT
    t.id,
    t.title,
    t.content,
    t.position,
    t.assignee_id,
    t.board_id,
    t.column_id,
    t.task_type_id,
    t.priority,
    t.last_modified_at,
    t.last_activity_at,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id' VALUE ta.id,
                           KEY 'file_path' VALUE ta.filepath,
                           KEY 'created_at' VALUE ta.created_at
            )
               )
        FROM attachments ta
        WHERE ta.related_task_id = t.id
    ) as attachments,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id' VALUE c.id,
                           KEY 'content' VALUE c.content,
                           KEY 'author_id' VALUE c.author_id,
                           KEY 'last_modified_at' VALUE c.last_modified_at,
                           KEY 'attachments' VALUE (
                    SELECT JSON_ARRAYAGG(
                        JSON_OBJECT(
                            KEY 'id' VALUE ca.id,
                            KEY 'file_path' VALUE ca.filepath,
                            KEY 'created_at' VALUE ca.created_at
                        )
                    )
                    FROM attachments ca
                    WHERE ca.related_comment_id = c.id
                )
            )
               )
        FROM comments c
        WHERE c.task_id = t.id
    ) as comments
FROM tasks t;

CREATE VIEW v_user_details AS
SELECT id, username, email, created_at, last_modified_at FROM users;

-- SEEDS (UUID v4 strings for H2 compatibility)
-- User IDs: 018fxxxx-...
INSERT INTO users (id, username, email, password_hash)
VALUES
    ('018f45a0-0001-7c3a-8692-710000000001', 'faroe', 'faroe@mail.com', '$2a$12$2WCVBoYUejMGGLN4RikHiuqMFfr.hJAR52q2qdyC9OJp48OqR1RvC'),
    ('018f45a0-0002-7c3a-8692-710000000002', 'bob', 'bob@okina.dev', 'hash2'),
    ('018f45a0-0003-7c3a-8692-710000000003', 'charlie', 'charlie@okina.dev', 'hash3'),
    ('018f45a0-0004-7c3a-8692-710000000004', 'diane', 'diane@okina.dev', 'hash4'),
    ('018f45a0-0005-7c3a-8692-710000000005', 'ethan', 'ethan@okina.dev', 'hash5');

INSERT INTO boards (id, title, color) VALUES
    ('018f45a0-0001-7c3a-8692-720000000001', 'Okina SaaS Roadmap', '#4CAF50');

INSERT INTO payments (id, provider_intent_id, amount, currency, status, subject_type, subject_id, subject_payload) VALUES
    ('018f45a0-0001-7c3a-8692-780000000001', 'pi_seed_okina', 500, 'EUR', 'PROCESSED', 'BOARD', '018f45a0-0001-7c3a-8692-720000000001', '{"title":"Okina SaaS Roadmap","color":"#4CAF50"}');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0001-7c3a-8692-720000000001', 'OWNER'),
    ('018f45a0-0002-7c3a-8692-710000000002', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER'),
    ('018f45a0-0003-7c3a-8692-710000000003', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER'),
    ('018f45a0-0004-7c3a-8692-710000000004', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER'),
    ('018f45a0-0005-7c3a-8692-710000000005', '018f45a0-0001-7c3a-8692-720000000001', 'MEMBER');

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
    '# 🧩 Drag and Drop...',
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

INSERT INTO boards (id, title, color) VALUES
    ('018f45a0-0002-7c3a-8692-720000000002', 'Refonte UI Mobile',     '#2196F3'),
    ('018f45a0-0003-7c3a-8692-720000000003', 'Beta Testing Pipeline', '#F44336'),
    ('018f45a0-0004-7c3a-8692-720000000004', 'Marketing Q3',          '#FF9800');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
    ('018f45a0-0002-7c3a-8692-710000000002', '018f45a0-0002-7c3a-8692-720000000002', 'OWNER'),
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0003-7c3a-8692-720000000003', 'OWNER'),
    ('018f45a0-0001-7c3a-8692-710000000001', '018f45a0-0004-7c3a-8692-720000000004', 'OWNER');

INSERT INTO task_types (id, label, color, board_id) VALUES
    ('018f45a0-0005-7c3a-8692-730000000005', 'Feature', '#4CAF50', '018f45a0-0002-7c3a-8692-720000000002'),
    ('018f45a0-0006-7c3a-8692-730000000006', 'Bug',     '#F44336', '018f45a0-0002-7c3a-8692-720000000002');

INSERT INTO `columns` (id, label, color, position, board_id) VALUES
    ('018f45a0-0005-7c3a-8692-740000000005', 'Todo',        '#9E9E9E', 1, '018f45a0-0002-7c3a-8692-720000000002'),
    ('018f45a0-0006-7c3a-8692-740000000006', 'In Progress', '#2196F3', 2, '018f45a0-0002-7c3a-8692-720000000002');
