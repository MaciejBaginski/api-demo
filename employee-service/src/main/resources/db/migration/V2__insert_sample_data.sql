INSERT INTO roles (id, name) VALUES
(1, 'Developer'),
(2, 'Tester'),
(3, 'Manager');

INSERT INTO employees (id, name, surname, hiring_date, role) VALUES
(100, 'Alice',   'Johnson',  DATE '2019-03-15', 1),
(101, 'Bob',     'Smith',    DATE '2020-06-10', 1),
(102, 'Carol',   'White',    DATE '2021-01-22', 2),
(103, 'David',   'Brown',    DATE '2018-11-03', 3),
(104, 'Eve',     'Taylor',   DATE '2022-07-19', 1),
(105, 'Frank',   'Miller',   DATE '2023-04-02', 2),
(106, 'Grace',   'Wilson',   DATE '2020-09-25', 3),
(107, 'Matt',     'Smith',   DATE '2025-03-12', 1);
