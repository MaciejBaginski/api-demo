package com.codetask.api.endpoints;

import com.codetask.exception.ExternalServiceException;
import com.codetask.exception.MissingDatabaseRecordException;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.dto.ProjectDto;
import com.codetask.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void shouldReturnProjectById() throws Exception {
        EmployeeDto employeeDto = new EmployeeDto(10L, "John", "Doe", LocalDate.of(2020, 1, 1), "Developer");
        ProjectDto projectDto = new ProjectDto(101L, "Project Test", List.of(employeeDto));

        Mockito.when(projectService.getProjectById(101L)).thenReturn(projectDto);

        mockMvc.perform(get("/projects/{id}", 101L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.name").value("Project Test"))
                .andExpect(jsonPath("$.employees[0].id").value(10))
                .andExpect(jsonPath("$.employees[0].name").value("John"))
                .andExpect(jsonPath("$.employees[0].surname").value("Doe"))
                .andExpect(jsonPath("$.employees[0].role").value("Developer"))
                .andExpect(jsonPath("$.employees[0].hiringDate").value(LocalDate.of(2020, 1, 1).toString()));
    }

    @Test
    void shouldHandleMissingProject() throws Exception {
        Mockito.when(projectService.getProjectById(99L))
                .thenThrow(new MissingDatabaseRecordException("Project", 99L));

        mockMvc.perform(get("/projects/{projectId}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Project not found"))
                .andExpect(jsonPath("$.requestedId").value(99));
    }

    @Test
    void shouldHandleInvalidUriParameter() throws Exception {
        mockMvc.perform(get("/projects/{projectId}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid parameter"))
                .andExpect(jsonPath("$.parameter").value("projectId"))
                .andExpect(jsonPath("$.value").value("abc"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'projectId'. Expected type: Long"));
    }

    @Test
    void shouldHandleExternalServiceException() throws Exception {
        Mockito.when(projectService.getProjectById(101L))
                .thenThrow(new ExternalServiceException("Failed to fetch data from external service", 101L));

        mockMvc.perform(get("/projects/{projectId}", 101L))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error happened when trying to fetch data from external service"))
                .andExpect(jsonPath("$.requestedId").value(101))
                .andExpect(jsonPath("$.details").value("Failed to fetch data from external service"));
    }
}