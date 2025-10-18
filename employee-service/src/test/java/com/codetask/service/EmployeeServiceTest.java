package com.codetask.service;

import com.codetask.exception.MissingDatabaseRecord;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.entity.Employee;
import com.codetask.model.entity.Role;
import com.codetask.model.mapper.EmployeeMapper;
import com.codetask.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnEmployeeDtoWhenEmployeeExists() {
        Role role = new Role(1L, "Developer");
        Employee employee = new Employee(100L, "John", "Doe", LocalDate.of(2020, 1, 1), role);

        EmployeeDto dto = new EmployeeDto(100L, "John", "Doe", LocalDate.of(2020, 1, 1), "Developer");

        when(employeeRepository.findById(100L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        EmployeeDto result = employeeService.getEmployeeById(100L);

        assertEquals(100L, dto.id());
        assertEquals("John", dto.name());
        assertEquals("Doe", dto.surname());
        assertEquals(LocalDate.of(2020, 1, 1), dto.hiringDate());
        assertEquals("Developer", dto.role());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(999L))
                .isInstanceOf(MissingDatabaseRecord.class)
                .hasFieldOrPropertyWithValue("recordType", "Employee")
                .hasFieldOrPropertyWithValue("requestedId", 999L);
    }
}