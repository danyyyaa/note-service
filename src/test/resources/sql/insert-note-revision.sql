INSERT INTO note_revisions (
    id,
    note_id,
    old_title,
    old_text,
    changed_at
)
VALUES (
           '22222222-2222-2222-2222-222222222222',
           '11111111-1111-1111-1111-111111111111',
           'Old title',
           'Old text',
           NOW()
       );