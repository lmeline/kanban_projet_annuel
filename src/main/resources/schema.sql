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
    id BIGINT PRIMARY KEY,
    username VARCHAR(70) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE boards (
    id BIGINT PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    color CHAR(7) NOT NULL,
    -- created_at : instant de création, immuable.
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    -- updated_at : technique. Maintenu automatiquement par la base à chaque UPDATE SQL.
    --              Ne jamais lire depuis le domaine. Utile pour audit / debug / sync.
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- last_modified_at : métier. Touche dès que l'agrégat Board change structurellement
    --                    (titre, couleur, membres, colonnes, task types).
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    -- last_activity_at : métier. Touche quand une activité a lieu dans le scope du board
    --                    (ajout/déplacement de tâche, commentaire…), via domain event.
    last_activity_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_intent_id VARCHAR(255) UNIQUE NOT NULL,
    amount BIGINT NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    subject_type VARCHAR(30) NOT NULL,
    subject_id BIGINT,
    subject_payload TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task_types (
    id BIGINT PRIMARY KEY,
    label VARCHAR(20) NOT NULL,
    color CHAR(7) NOT NULL,
    board_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    UNIQUE(label, board_id),
    UNIQUE(color, board_id)
);

CREATE TABLE `columns` (
    id BIGINT PRIMARY KEY,
    label VARCHAR(50) NOT NULL,
    color CHAR(7) NOT NULL,
    position INTEGER NOT NULL,
    board_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    UNIQUE (label, board_id),
    UNIQUE (color, board_id)
);

CREATE TABLE boards_members (
    user_id BIGINT,
    board_id BIGINT,
    board_role ENUM('OWNER', 'MEMBER'),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    PRIMARY KEY(board_id, user_id)
);

CREATE TABLE tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    `priority` ENUM('LOW', 'MEDIUM', 'HIGH'),
    position INTEGER NOT NULL,
    board_id BIGINT NOT NULL,
    task_type_id BIGINT NOT NULL,
    column_id BIGINT NOT NULL,
    assignee_id BIGINT,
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
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    content TEXT NOT NULL,
    author_id BIGINT,
    task_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_modified_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (task_id) REFERENCES tasks(id)
);

CREATE TABLE attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    filepath TEXT NOT NULL,
    uploaded_by_id BIGINT,
    related_task_id BIGINT,

    related_comment_id BIGINT,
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

-- USERS
-- Seed identifiers use small explicit BIGINTs (the column accepts any 64-bit value).
-- Runtime registrations use TSID-generated IDs (~10^18 range), no collision possible.
INSERT INTO users (id, username, email, password_hash)
VALUES
    (1, 'faroe', 'faroe@mail.com', '$2a$12$2WCVBoYUejMGGLN4RikHiuqMFfr.hJAR52q2qdyC9OJp48OqR1RvC'),
    (2, 'bob', 'bob@okina.dev', 'hash2'),
    (3, 'charlie', 'charlie@okina.dev', 'hash3'),
    (4, 'diane', 'diane@okina.dev', 'hash4'),
    (5, 'ethan', 'ethan@okina.dev', 'hash5');

INSERT INTO boards (id, title, color) VALUES
    (1, 'Okina SaaS Roadmap', '#4CAF50');

INSERT INTO payments (provider_intent_id, amount, currency, status, subject_type, subject_id, subject_payload) VALUES
    ('pi_seed_okina', 500, 'EUR', 'PROCESSED', 'BOARD', 1, '{"title":"Okina SaaS Roadmap","color":"#4CAF50"}');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
                                                               (1, 1, 'OWNER'),
                                                               (2, 1, 'MEMBER'),
                                                               (3, 1, 'MEMBER'),
                                                               (4, 1, 'MEMBER'),
                                                               (5, 1, 'MEMBER');

INSERT INTO task_types (id, label, color, board_id) VALUES
                                                        (1, 'Feature', '#4CAF50', 1),
                                                        (2, 'Bug', '#F44336', 1),
                                                        (3, 'Improvement', '#2196F3', 1),
                                                        (4, 'Tech Debt', '#FF9800', 1);

INSERT INTO `columns` (id, label, color, position, board_id) VALUES
                                                             (1, 'Todo', '#9E9E9E', 1, 1),
                                                             (2, 'In Progress', '#2196F3', 2, 1),
                                                             (3, 'Review', '#FF9800', 3, 1),
                                                             (4, 'Done', '#4CAF50', 4, 1);

INSERT INTO tasks
(title, content, priority, position, board_id, task_type_id, column_id, assignee_id)
VALUES

-- TODO
(
    'Concevoir système de notifications',
    '# 🔔 Notifications

    ## Objectif
    Permettre aux utilisateurs de recevoir des notifications en temps réel.

    ## Cas d''usage
    - Nouveau commentaire
    - Attribution de tâche
    - Changement de statut

    ## Approche
    - Polling (MVP)
    - WebSocket (phase 2)

    ## Questions
    - Stockage en base ou Redis ?
    - Notifications email nécessaires ?
    ',
    'MEDIUM', 1, 1, 1, 1, 4
),

(
    'Créer endpoint API boards',
    '# 🌐 API Boards

    ## Endpoints
    ~~~http
    GET /boards
    POST /boards
    GET /boards/{id}
    DELETE /boards/{id}
    ~~~

    ## Contraintes
    - Auth obligatoire
    - Vérification du rôle utilisateur

    ## Validation
    - title requis (max 50 chars)
    ',
    'HIGH', 2, 1, 1, 1, 2
),

-- IN PROGRESS
(
    'Implémenter drag and drop',
    '# 🧩 Drag and Drop

    ## Objectif
    Permettre de déplacer les tâches entre colonnes.

    ## Stack
    - dnd-kit

    ## À faire
    - [x] Setup lib
    - [ ] Gestion du reorder
    - [ ] Sync backend

    ## Edge cases
    - déplacement rapide
    - conflits de position
    ',
    'HIGH', 1, 1, 3, 2, 3
),

(
    'Corriger bug duplication tâches',
    '# 🐛 Bug duplication

    ## Description
    Une tâche est créée en double lors d''un double clic rapide.

    ## Reproduction
    1. Cliquer rapidement sur créer
    2. Observer duplication

    ## Hypothèse
    Problème de debounce côté front

    ## Fix
    ~~~js
    debounce(createTask, 300)
    ~~~
    ',
    'HIGH', 2, 1, 2, 2, 3
),

-- REVIEW
(
    'Ajouter pièces jointes',
    '# 📎 Attachments

    ## Fonctionnalité
    Permettre d''attacher des fichiers aux tâches.

    ## Types supportés
    - Images
    - PDF
    - Documents

    ## Backend
    - stockage local (MVP)
    - S3 plus tard

    ## Sécurité
    - vérifier MIME type
    - limiter taille (5MB)
    ',
    'MEDIUM', 1, 1, 1, 3, 1
),

-- DONE
(
    'Mettre en place authentification',
    '# 🔐 Authentification

    ## Implémenté
    - Login / Register
    - Hash password (bcrypt)
    - Middleware auth

    ## Améliorations
    - Refresh token
    - OAuth

    ## Notes
    Système stable en production
    ',
    'HIGH', 1, 1, 1, 4, 1
),

(
    'Créer schéma base de données',
    '# 🧱 Database

    ## Tables
    - users
    - boards
    - tasks
    - comments

    ## Contraintes
    - clés étrangères OK
    - cascade delete actif

    ## Améliorations
    - ajouter index
    - optimiser requêtes
    ',
    'HIGH', 2, 1, 4, 4, 2
);


INSERT INTO comments (content, author_id, task_id) VALUES

                                                       (
                                                           'Franchement la partie notifications mérite qu''on anticipe Redis dès maintenant.

                                                           Sinon on va devoir tout refactor plus tard 😅',
                                                           2, 1
                                                       ),

                                                       (
                                                           'Pas faux.

                                                           On peut partir sur DB pour le MVP et abstraire avec un service pour switch facilement.',
                                                           1, 1
                                                       ),

                                                       (
                                                           'Pour l''API boards, pense à filtrer par utilisateur connecté.

                                                           Sinon on expose toutes les boards 😬',
                                                           3, 2
                                                       ),

                                                       (
                                                           'Oui bien vu.

                                                           Je vais ajouter un scope + middleware.',
                                                           2, 2
                                                       ),

                                                       (
                                                           'Le drag and drop fonctionne bien en local 👍

                                                           Par contre j''ai un bug quand je change rapidement de colonne.',
                                                           4, 3
                                                       ),

                                                       (
                                                           'Yes j''ai vu aussi.

                                                           Je pense que c''est un problème de state non synchronisé.',
                                                           3, 3
                                                       ),

                                                       (
                                                           'Le debounce corrige bien le bug de duplication.

                                                           Testé avec spam click 👌',
                                                           5, 4
                                                       ),

                                                       (
                                                           'Nice !

                                                           On devrait aussi désactiver le bouton pendant la requête.',
                                                           2, 4
                                                       ),

                                                       (
                                                           'Pour les pièces jointes, on limite à 5MB c''est suffisant ?

                                                           Certains users vont vouloir uploader des gros PDF.',
                                                           1, 5
                                                       ),

                                                       (
                                                           'On peut commencer comme ça et ajuster selon usage.

                                                           Sinon stockage va exploser.',
                                                           4, 5
                                                       ),

                                                       (
                                                           'L''auth fonctionne nickel.

                                                           Testé login + register + logout.',
                                                           3, 6
                                                       ),

                                                       (
                                                           'Top 👍

                                                           Prochaine étape : refresh token.',
                                                           2, 6
                                                       ),

                                                       (
                                                           'La base est clean.

                                                           Par contre il manque des index sur tasks.',
                                                           5, 7
                                                       ),

                                                       (
                                                           'Oui clairement.

                                                           On ajoutera ça avant la mise en prod.',
                                                           1, 7
                                                       );

INSERT INTO attachments (filepath, uploaded_by_id, related_task_id, related_comment_id) VALUES
                                                                                            ('uploads/specs_notifications_v1.pdf', 1, 1, NULL),
                                                                                            ('uploads/api_boards_postman_collection.json', 2, 2, NULL),
                                                                                            ('uploads/drag_drop_demo.gif', 4, 3, NULL),
                                                                                            ('uploads/bug_screenshot.png', 3, 4, NULL),
                                                                                            ('uploads/comment_discussion.txt', 2, NULL, 1),
                                                                                            ('uploads/review_notes.md', 4, NULL, 5);


-- ============================================================
-- Additional boards
-- Board 2 : faroe (user_id=1) is NOT a member → 403 testing
-- Board 3 & 4 : faroe is OWNER → visible on dashboard
-- ============================================================

INSERT INTO boards (id, title, color) VALUES
    (2, 'Refonte UI Mobile', '#2196F3'),
    (3, 'Beta Testing Pipeline', '#F44336'),
    (4, 'Marketing Q3', '#FF9800');

INSERT INTO boards_members (user_id, board_id, board_role) VALUES
    -- Board 2 : owner=bob, members=charlie+diane (PAS faroe)
    (2, 2, 'OWNER'),
    (3, 2, 'MEMBER'),
    (4, 2, 'MEMBER'),
    -- Board 3 : owner=faroe, member=bob
    (1, 3, 'OWNER'),
    (2, 3, 'MEMBER'),
    -- Board 4 : owner=faroe, member=ethan
    (1, 4, 'OWNER'),
    (5, 4, 'MEMBER');

INSERT INTO task_types (id, label, color, board_id) VALUES
    (5,  'Feature', '#4CAF50', 2),
    (6,  'Bug',     '#F44336', 2),
    (7,  'Feature', '#4CAF50', 3),
    (8,  'Bug',     '#F44336', 3),
    (9,  'Feature', '#4CAF50', 4),
    (10, 'Bug',     '#F44336', 4);

INSERT INTO `columns` (id, label, color, position, board_id) VALUES
    (5,  'Todo',        '#9E9E9E', 1, 2),
    (6,  'In Progress', '#2196F3', 2, 2),
    (7,  'Done',        '#4CAF50', 3, 2),
    (8,  'Todo',        '#9E9E9E', 1, 3),
    (9,  'In Progress', '#2196F3', 2, 3),
    (10, 'Done',        '#4CAF50', 3, 3),
    (11, 'Todo',        '#9E9E9E', 1, 4),
    (12, 'In Progress', '#2196F3', 2, 4),
    (13, 'Done',        '#4CAF50', 3, 4);