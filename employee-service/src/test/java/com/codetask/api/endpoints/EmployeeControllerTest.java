package com.codetask.api.endpoints;

import com.codetask.exception.MissingDatabaseRecordException;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void shouldReturnEmployeeById() throws Exception {
        EmployeeDto dto = new EmployeeDto(101L, "John", "Doe", LocalDate.of(2020, 1, 1), "Developer");

        Mockito.when(employeeService.getEmployeeById(101L)).thenReturn(dto);

        mockMvc.perform(get("/employees/{id}", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.surname").value("Doe"))
                .andExpect(jsonPath("$.role").value("Developer"))
                .andExpect(jsonPath("$.hiringDate").value(LocalDate.of(2020, 1, 1).toString()));
    }

    @Test
    void shouldHandleMissingEmployee() throws Exception {
        Mockito.when(employeeService.getEmployeeById(99L))
                .thenThrow(new MissingDatabaseRecordException("Employee", 99L));

        mockMvc.perform(get("/employees/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Employee not found"))
                .andExpect(jsonPath("$.requestedId").value(99));
    }

    @Test
    void shouldHandleInvalidUriParameter() throws Exception {
        mockMvc.perform(get("/employees/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid parameter"))
                .andExpect(jsonPath("$.parameter").value("employeeId"))
                .andExpect(jsonPath("$.value").value("abc"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'employeeId'. Expected type: Long"));
    }
}
