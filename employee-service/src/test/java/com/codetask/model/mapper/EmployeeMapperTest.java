package com.codetask.model.mapper;

import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.entity.Employee;
import com.codetask.model.entity.Role;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = Mappers.getMapper(EmployeeMapper.class);

    @Test
    void shouldMapEmployeeToDto() {
        Role role = new Role(1L, "Developer");
        Employee employee = new Employee(100L, "John", "Doe", LocalDate.of(2020, 1, 1), role);

        EmployeeDto result = mapper.toDto(employee);

        assertEquals(101L, result.id());
        assertEquals("John", result.name());
        assertEquals("Doe", result.surname());
        assertEquals(LocalDate.of(2020, 1, 1), result.hiringDate());
        assertEquals("Developer", result.role());
    }
}