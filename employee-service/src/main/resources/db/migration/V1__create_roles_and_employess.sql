CREATE TABLE roles (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE employees (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    surname VARCHAR(100) NOT NULL,
    hiring_date DATE NOT NULL,
    role BIGINT NOT NULL,
    CONSTRAINT fk_employees_roles
        FOREIGN KEY (role)
        REFERENCES roles(id)
);