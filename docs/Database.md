# Database

Both services uses their own database, both are `Postgres` v.16. Migration of example data is done by using `Flyway`,
scripts resides in `<service>/src/main/resources/db/migration` directory.

## `employee-service`

Database for `employee-service` consist of two tables, joined by FK:

- **employees**

| Column        | Type           | Constraints                           |
|:--------------|:---------------|:--------------------------------------|
| `id`          | `BIGINT`       | `PRIMARY KEY`                         |
| `name`        | `VARCHAR(100)` | `NOT NULL`                            |
| `surname`     | `VARCHAR(100)` | `NOT NULL`                            |
| `hiring_date` | `DATE`         | `NOT NULL`                            |
| `role`        | `BIGINT`       | `NOT NULL`, `FOREIGN KEY → roles(id)` |

- **roles**

| Column | Type           | Constraints   |    
|:-------|:---------------|:--------------|
| `id`   | `BIGINT`       | `PRIMARY KEY` |    
| `name` | `VARCHAR(100)` | `NOT NULL`    | 

Example data: [data.sql](../employee-service/src/main/resources/db/migration/V2__insert_sample_data.sql)

## `project-service`

Database for `project-service` consist of two tables, joined by FK:

- **projects**

| Column | Type           | Constraints   |
|:-------|:---------------|:--------------|
| `id`   | `BIGINT`       | `PRIMARY KEY` |
| `name` | `VARCHAR(100)` | `NOT NULL`    |

- **project_assignments**

| Column                    | Type     | Constraints                              |
|:--------------------------|:---------|:-----------------------------------------|
| `project_id`              | `BIGINT` | `NOT NULL`, `FOREIGN KEY → projects(id)` |
| `employee_id`             | `BIGINT` | `NOT NULL`                               |
| *(composite primary key)* | —        | `PRIMARY KEY (project_id, employee_id)`  |

Example data: [data.sql](../project-service/src/main/resources/db/migration/V2__insert_sample_data.sql)
