package com.codetask.model.dto;

import java.util.List;

public record ProjectDto(Long id, String name, List<EmployeeDto> employees) {

}
