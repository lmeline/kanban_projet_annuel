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
      GREATEST(
          COALESCE((SELECT MAX(h.moved_at) FROM task_column_transitions h WHERE h.task_id = t.id), t.created_at),
          COALESCE((SELECT MAX(c.created_at) FROM comments c WHERE c.task_id = t.id),            t.created_at),
          t.created_at
      ) AS last_activity_at,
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

CREATE VIEW list_user_tasks AS (
  SELECT
      lt.id,
      lt.title,
      lt.priority,
      lt.last_activity_at,
      lt.board_id,
      lt.assignee_id,
      lt.comments_count,
      b.title  AS board_name,
      tt.label AS task_type_name,
      tt.color AS task_type_color,
      c.label  AS column_name,
      c.color  AS column_color
  FROM list_tasks lt
           JOIN boards b      ON lt.board_id = b.id
           JOIN task_types tt ON lt.task_type_id = tt.id
           JOIN `columns` c   ON lt.column_id = c.id
);

CREATE VIEW task_details AS
SELECT
    t.id,
    t.title,
    t.content,
    t.priority,
    t.board_id,
    t.position,
    t.column_id,
    t.assignee_id,
    t.task_type_id,
    GREATEST(
        t.updated_at,
        COALESCE((SELECT MAX(at.created_at) FROM attachments at WHERE at.related_task_id = t.id), t.updated_at)
    ) AS last_modified_at,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id'           VALUE tat.id,
                           KEY 'filepath'     VALUE tat.filepath,
                           KEY 'fileName'     VALUE tat.file_name,
                           KEY 'uploadedById' VALUE tat.uploaded_by_id
            )
               )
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
                           KEY 'lastModifiedAt' VALUE cm.updated_at
            )
               )
        FROM comments cm
                 JOIN users ca ON cm.author_id = ca.id
        WHERE cm.task_id = t.id
    ) as comments,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id'              VALUE h.id,
                           KEY 'fromColumnId'    VALUE h.from_column_id,
                           KEY 'fromColumnLabel' VALUE fc.label,
                           KEY 'fromColumnColor' VALUE fc.color,
                           KEY 'toColumnId'      VALUE h.to_column_id,
                           KEY 'toColumnLabel'   VALUE tc.label,
                           KEY 'toColumnColor'   VALUE tc.color,
                           KEY 'actorId'         VALUE h.actor_id,
                           KEY 'actorUsername'   VALUE ua.username,
                           KEY 'movedAt'         VALUE h.moved_at
            ) ORDER BY h.moved_at DESC
               )
        FROM task_column_transitions h
                 LEFT JOIN `columns` fc ON h.from_column_id = fc.id
                 LEFT JOIN `columns` tc ON h.to_column_id = tc.id
                 LEFT JOIN users ua ON h.actor_id = ua.id
        WHERE h.task_id = t.id
    ) as column_transitions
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
        SELECT JSON_ARRAYAGG(JSON_OBJECT(KEY 'id' VALUE c.id, KEY 'label' VALUE c.label, KEY 'color' VALUE c.color) ORDER BY c.position)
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
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id'             VALUE ta.id,
                           KEY 'file_path'      VALUE ta.filepath,
                           KEY 'file_name'      VALUE ta.file_name,
                           KEY 'uploaded_by_id' VALUE ta.uploaded_by_id,
                           KEY 'created_at'     VALUE ta.created_at
            )
               )
        FROM attachments ta
        WHERE ta.related_task_id = t.id
    ) as attachments,
    (
        SELECT JSON_ARRAYAGG(
                       JSON_OBJECT(
                           KEY 'id'               VALUE c.id,
                           KEY 'content'          VALUE c.content,
                           KEY 'author_id'        VALUE c.author_id,
                           KEY 'last_modified_at' VALUE c.updated_at
            )
               )
        FROM comments c
        WHERE c.task_id = t.id
    ) as comments
FROM tasks t;

CREATE VIEW v_user_details AS
SELECT id, username, email, created_at, last_modified_at FROM users;
