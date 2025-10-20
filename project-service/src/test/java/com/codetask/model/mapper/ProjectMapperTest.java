package com.codetask.model.mapper;

import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.dto.ProjectDto;
import com.codetask.model.entity.Project;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

class ProjectMapperTest {

    private final ProjectMapper mapper = new ProjectMapper();

    @Test
    void shouldMapProjectToDto() {
        EmployeeDto employeeDto = new EmployeeDto(10L, "John", "Doe", LocalDate.of(2020, 1, 1), "Developer");
        List<EmployeeDto> employeeDtoList = List.of(employeeDto);
        Project project = new Project(101L, "Project Test", Collections.emptySet());

        ProjectDto result = mapper.toDto(project, employeeDtoList);

        assertEquals(101L, result.id());
        assertEquals("Project Test", result.name());
        assertIterableEquals(employeeDtoList, result.employees());
    }
}