-- Read-side projections used by the query repositories.
-- v_*  : aggregate hydration (write-side rehydration)
-- list_* / *_details : projection-oriented views (read models)

CREATE VIEW board_details AS
SELECT
    b.id,
    b.title,
    b.color,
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
       COALESCE(
               (
                   SELECT MAX(t.created_at)
                   FROM tasks t
                   WHERE t.board_id = b.id
               ),
               b.created_at
       ) AS last_activity_at,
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
   GROUP BY b.id, b.title, b.color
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
      t.task_type_id,
      t.column_id,
      t.assignee_id,
      (
          SELECT COUNT(*)
          FROM comments c
          WHERE c.task_id = t.id
      ) AS comments_count
  FROM tasks t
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
    t.column_id,
    t.assignee_id,
    t.task_type_id,
    (
        SELECT JSON_ARRAYAGG(tat.filepath)
        FROM attachments tat
        WHERE tat.related_task_id = t.id
    ) as attachments,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'commentId'      VALUE cm.id,
                           KEY 'taskId'         VALUE cm.task_id,
                           KEY 'content'        VALUE cm.content,
                           KEY 'authorId'       VALUE ca.id,
                           KEY 'authorUsername' VALUE ca.username,
                           KEY 'authorEmail'    VALUE ca.email,
                           KEY 'lastModifiedAt' VALUE cm.last_modified_at
            )
               )
        FROM comments cm
                 JOIN users ca ON cm.author_id = ca.id
        WHERE cm.task_id = t.id
    ) as comments
FROM tasks t;

CREATE VIEW v_board_aggregate AS
SELECT
    b.id,
    b.title,
    b.color,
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
