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
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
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
    board_role ENUM('OWNER', 'MEMBER', 'ADMIN'),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    PRIMARY KEY(board_id, user_id)
);

CREATE TABLE tasks (
    id UUID PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    content TEXT,
    `priority` ENUM('LOW', 'MEDIUM', 'HIGH'),
    position DOUBLE NOT NULL,
    board_id UUID NOT NULL,
    task_type_id UUID NOT NULL,
    column_id UUID NOT NULL,
    assignee_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE(title, board_id),
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE RESTRICT,
    FOREIGN KEY (column_id) REFERENCES `columns`(id) ON DELETE RESTRICT,
    FOREIGN KEY (task_type_id) REFERENCES task_types(id) ON DELETE RESTRICT,
    FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE task_column_transitions (
    id UUID PRIMARY KEY,
    task_id UUID NOT NULL,
    from_column_id UUID,
    to_column_id UUID,
    actor_id UUID,
    moved_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (from_column_id) REFERENCES `columns`(id) ON DELETE SET NULL,
    FOREIGN KEY (to_column_id) REFERENCES `columns`(id) ON DELETE SET NULL,
    FOREIGN KEY (actor_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE comments (
    id UUID PRIMARY KEY,
    content TEXT NOT NULL,
    author_id UUID,
    task_id UUID,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
);

CREATE TABLE attachments (
    id UUID PRIMARY KEY,
    filepath TEXT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    uploaded_by_id UUID,
    related_task_id UUID NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (related_task_id) REFERENCES tasks(id) ON DELETE CASCADE
);

CREATE TABLE outbox_events (
   id UUID PRIMARY KEY,
   type VARCHAR(100) NOT NULL,
   payload TEXT NOT NULL,
   occurred_at DATETIME DEFAULT CURRENT_TIMESTAMP,
   processed_at DATETIME,
   attempts INT NOT NULL DEFAULT 0,
   last_error VARCHAR(1024)
);
CREATE INDEX idx_outbox_pending ON outbox_events(processed_at, attempts);
