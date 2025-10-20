# Service Details

## `employee-service`

Service follows simple pattern when endpoint is called:

`EmployeeController -> EmployeeService -> EmployeeRepository`

Returned object (`Employee` with attached `Role`) is mapped from `Entity` to its respective dto - `EmployeeDto` - using mapstruct in form of `EmployeeMapper` which flatten `Role` into `String` and prepare in that way object to be returned by controller as a response to API call.

In case `Employee` is not fetched properly custom exception `MissingDatabaseRecordException` is thrown, which then is handled by `GlobalExceptionHandler` to create human-friendly message.

### Tests

Logic is tested using unit tests (wherever applicable) and integration tests which are using `wiremock` and `testcontainers` (could be found in `src/test/java/com/codetask/integration`).


## `project-service`

Service follows similar pattern when endpoint is called to fetch the project details:

`ProjectController -> ProjectService -> ProjectRepository`

In case `Project` is not fetched properly custom exception `MissingDatabaseRecordException` is thrown, which then is handled by `GlobalExceptionHandler` to create human-friendly message.

If project exists following calls happens:

`ProjectService -> EmployeeClient`

In async manner fetched ids are used to call `employee-service` to get `EmployeeDto` for each, and then all of them are combined with previous `Project` in `ProjectMapper` to build `ProjectDto` that subsequently is used as a response in `ProjectController`.

In case exception happen during fetching any of `EmployeeDto`, proper custom `EmployeeClientException` is thrown with details on which id was requested and what a reason exactly was, then it is logged and rethrown as `ExternalServiceException` that is subsequently handled by `GlobalExceptionHandler`. Decision was made to do it in such way to not expose specific details of internal calls to external user. 

In current implementation request will fail if any `EmployeeDto` was not fetched correctly.

### Tests

Logic is tested using unit tests (wherever applicable) and integration tests which are using `wiremock` and `testcontainers` (could be found in `src/test/java/com/codetask/integration`).

### Monitoring

As kind of demonstration simple metric was added to measure the fetching time using `micrometer`. After executing at least one request to `/projects/{id}` endpoint metrics should be available under following endpoint:
```
GET /actuator/metrics/employee.client.request
```

Response should look like this:

```
{
  "name": "employee.client.request",
  "description": "Time taken to fetch data from Employee API",
  "baseUnit": "seconds",
  "measurements": [
    {
      "statistic": "COUNT",
      "value": 6
    },
    {
      "statistic": "TOTAL_TIME",
      "value": 0.558219879
    },
    {
      "statistic": "MAX",
      "value": 0.506632926
    }
  ],
  "availableTags": [
    {
      "tag": "employee.id",
      "values": [
        "107",
        "100"
      ]
    },
    {
      "tag": "application",
      "values": [
        "project-service"
      ]
    }
  ]
}
```


