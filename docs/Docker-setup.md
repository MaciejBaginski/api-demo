# Docker setup

Application is build and deployed using `docker-compose.yml` and separate `Dockerfile` for each module.
Configurability is achieved by injecting environment variables, which allow to adjust things like database information
or ports on which services should be deployed.

Using `.env` file you can adjust values for each service, like:

- DB settings:

```
DB_HOST
DB_PORT
DB_NAME
DB_USER
DB_PASS
```

- JPA/Spring settings:

```
DB_DDL_AUTO
SPRING_PROFILES_ACTIVE
SERVER_PORT
```

- for `project-service` only, url for `employee-service` endpoint:

```
PROJECT_EMPLOYEE_SERVICE_URL
```

Some of this environment variables are used later in `Spring` config file to override default values -
`application-docker.yml`.