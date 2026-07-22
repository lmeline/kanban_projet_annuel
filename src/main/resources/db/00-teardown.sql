-- Drop existing schema objects in reverse dependency order.
-- Views first (they reference tables), then tables (FK order from leaves to roots).

DROP VIEW IF EXISTS v_user_details;
DROP VIEW IF EXISTS list_user_tasks;
DROP VIEW IF EXISTS list_tasks;
DROP VIEW IF EXISTS v_board_aggregate;
DROP VIEW IF EXISTS v_task_aggregate;
DROP VIEW IF EXISTS list_boards;
DROP VIEW IF EXISTS task_details;
DROP VIEW IF EXISTS board_details;

DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS task_column_transitions;
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS boards_members;
DROP TABLE IF EXISTS columns;
DROP TABLE IF EXISTS task_types;
DROP TABLE IF EXISTS board_purchases;
DROP TABLE IF EXISTS boards;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS outbox_events;
