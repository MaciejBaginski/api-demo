# API-Demo

This repository contains easy-to-run setup of 2 microservices with separate databases that expose REST API for fetching
data.

## Technologies

- Java: 17
- Spring Boot: 3.5.6
- Postgres: 16
- Wiremock: 3.9.2
- Mapstruct: 1.6.3

All dependencies could be found in respective `pom.xml` files.

## How to run

Copy this repository to your local machine and just run:

```
docker compose up
```

To stop all services use:

```
docker compose down
```

## Overview

Setup consist two services with its own databases:

- `employee-service` - allows to fetch example data about employees from `employee_db` by API on (default) `8081` port
- `project-service` - allows to fetch example data about projects from `projects_db` by API on (default) `8082` port, to
  get details about employees for requested project it calls `employee-service` API

Below you can find links to details about each part of this project:

- [Endpoints](./docs/Endpoints.md)
- [Database](./docs/Database.md)
- [Docker Setup](./docs/Docker-setup.md)
- [Service Implementation Details](./docs/Services.md)
