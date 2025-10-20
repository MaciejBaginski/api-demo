# Endpoints

## `employee-service`

### `GET /employees/{id}`

Params:

- `id` - id of the employee, for which service should return data if available (example data contains ids in inclusive
  range of 100-107)

Response:

- if request is valid and data exists it will return full set of data about selected employee with `200 OK` status:

```
GET /employees/101

{
    "id": 101,
    "name": "Bob",
    "surname": "Smith",
    "hiringDate": "2020-06-10",
    "role": "Developer"
}
```

- if data is not available it will return message with `404 NOT FOUND` status:

```
GET /employees/10

{
    "requestedId": 10,
    "error": "Employee not found"
}
```

- if id passed was invalid it will return message with details with `400 BAD REQUEST` status:

```
GET /employees/abc

{
    "error": "Invalid parameter",
    "parameter": "employeeId",
    "value": "abc",
    "message": "Invalid value for parameter 'employeeId'. Expected type: Long"
}
```

## `project-service`

### `GET /projects/{id}`

Params:

- `id` - id of the project, for which service should return data if available (example data contains ids in inclusive
  range of 1001-1004)

Response:

- if request is valid and data exists it will return full set of data about selected project, together with employee
  data, with `200 OK` status:

```
GET /projects/1004

{
    "id": 1004,
    "name": "KTM Support",
    "employees": [
        {
            "id": 100,
            "name": "Alice",
            "surname": "Johnson",
            "hiringDate": "2019-03-15",
            "role": "Developer"
        },
        {
            "id": 107,
            "name": "Matt",
            "surname": "Smith",
            "hiringDate": "2025-03-12",
            "role": "Developer"
        }
    ]
}
```

- if data is not available it will return message with `404 NOT FOUND` status:

```
GET /projects/10

{
    "error": "Project not found",
    "requestedId": 10
}
```

- if id passed was invalid it will return message with details with `400 BAD REQUEST` status:

```
GET /projects/abc

{
    "error": "Invalid parameter",
    "parameter": "projectId",
    "value": "abc",
    "message": "Invalid value for parameter 'projectId'. Expected type: Long"
}
```

- if request will fail due to issues related to communication/data between services it will return message with details
  with `500 INTERNAL SERVER ERROR` status:

```
GET /projects/1004 (timeout on employee-service)

{
    "requestedId": 1004,
    "error": "Error happened when trying to fetch data from external service",
    "details": "Some employee data could not be retrieved for requested project"
}
```

(Details will be logged in the service)
