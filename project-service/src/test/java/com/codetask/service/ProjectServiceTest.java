package com.codetask.service;

import com.codetask.client.EmployeeClient;
import com.codetask.exception.ExternalServiceException;
import com.codetask.exception.MissingDatabaseRecordException;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.dto.ProjectDto;
import com.codetask.model.entity.Project;
import com.codetask.model.mapper.ProjectMapper;
import com.codetask.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EmployeeClient employeeClient;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnProjectWithEmployees() {
        Long projectId = 1L;
        Project project = new Project(projectId, "Project Test", Set.of(100L, 101L));

        EmployeeDto emp1 = new EmployeeDto(100L, "John", "Doe", null, "Developer");
        EmployeeDto emp2 = new EmployeeDto(101L, "Jane", "Smith", null, "Manager");
        List<EmployeeDto> employeeDtoList = List.of(emp1, emp2);

        ProjectDto expectedDto = new ProjectDto(projectId, "Project Test", employeeDtoList);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(employeeClient.getEmployeeById(100L)).thenReturn(CompletableFuture.completedFuture(emp1));
        when(employeeClient.getEmployeeById(101L)).thenReturn(CompletableFuture.completedFuture(emp2));
        when(projectMapper
                .toDto(eq(project),
                        argThat(list -> list.size() == employeeDtoList.size() && list.containsAll(employeeDtoList))))
                .thenReturn(expectedDto);

        ProjectDto result = projectService.getProjectById(projectId);

        assertEquals(projectId, result.id());
        assertEquals("Project Test", result.name());
        assertIterableEquals(employeeDtoList, result.employees());
    }

    @Test
    void shouldThrowWhenProjectNotFound() {
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(999L))
                .isInstanceOf(MissingDatabaseRecordException.class)
                .hasFieldOrPropertyWithValue("recordType", "Project")
                .hasFieldOrPropertyWithValue("requestedId", 999L);
    }

    @Test
    void shouldThrowWhenEmployeeDataIsMissing() {
        Long projectId = 1L;
        Project project = new Project(projectId, "Project Test", Set.of(100L, 101L));

        EmployeeDto emp1 = new EmployeeDto(100L, "John", "Doe", null, "Developer");

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(employeeClient.getEmployeeById(100L)).thenReturn(CompletableFuture.completedFuture(emp1));
        when(employeeClient.getEmployeeById(101L))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("test exception")));

        assertThatThrownBy(() -> projectService.getProjectById(projectId))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("Some employee data could not be retrieved for requested project")
                .hasFieldOrPropertyWithValue("requestedId", projectId);
    }
}
