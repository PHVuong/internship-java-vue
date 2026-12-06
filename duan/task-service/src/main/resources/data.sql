MERGE INTO task_statuses (code, label, sort_order) KEY (code)
    VALUES
    ('TODO', 'Cần làm', 1),
    ('DOING', 'Đang làm', 2),
    ('DONE', 'Hoàn thành', 3);