CREATE TABLE projects (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE project_assignments (
    project_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    PRIMARY KEY (project_id, employee_id),
    CONSTRAINT fk_project_assignment_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
);