CREATE TABLE IF NOT EXISTS projects (
                                        id UUID PRIMARY KEY,
                                        owner_id UUID NOT NULL,
                                        name VARCHAR(100) NOT NULL
    );

CREATE TABLE IF NOT EXISTS task_statuses (
                                             code VARCHAR(20) PRIMARY KEY,
    label VARCHAR(50) NOT NULL,
    sort_order INTEGER NOT NULL
    );

CREATE TABLE IF NOT EXISTS tasks (
                                     id UUID PRIMARY KEY,
                                     project_id UUID NOT NULL,
                                     title VARCHAR(120) NOT NULL,
    description VARCHAR(1000) NOT NULL DEFAULT '',
    status_code VARCHAR(20) NOT NULL,

    CONSTRAINT fk_tasks_project
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,

    CONSTRAINT fk_tasks_status
    FOREIGN KEY (status_code) REFERENCES task_statuses (code)
    );