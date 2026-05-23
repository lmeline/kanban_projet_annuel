-- Read-side projections used by the query repositories.
-- v_*  : aggregate hydration (write-side rehydration)
-- list_* / *_details : projection-oriented views (read models)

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
