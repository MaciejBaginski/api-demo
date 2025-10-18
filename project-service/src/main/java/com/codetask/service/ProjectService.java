package com.codetask.service;

import com.codetask.exception.EmployeeClientException;
import com.codetask.exception.ExternalServiceException;
import com.codetask.exception.MissingDatabaseRecordException;
import com.codetask.client.EmployeeClient;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.dto.ProjectDto;
import com.codetask.model.entity.Project;
import com.codetask.model.mapper.ProjectMapper;
import com.codetask.repository.ProjectRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Service
@Log4j2
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final EmployeeClient employeeClient;
    private final ProjectMapper projectMapper;

    @Autowired
    public ProjectService(ProjectRepository projectRepository,
                          EmployeeClient employeeClient,
                          ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.employeeClient = employeeClient;
        this.projectMapper = projectMapper;
    }

    public ProjectDto getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new MissingDatabaseRecordException("Project", id));

        return projectMapper.toDto(project, getEmployeesForProject(id, project.getEmployeeIds()));
    }

    private List<EmployeeDto> getEmployeesForProject(Long projectId, Set<Long> employeeIds) {
        List<EmployeeDto> employeeDtos = employeeIds.stream()
                .map(employeeClient::getEmployeeById)
                .map(future -> future.exceptionally(ex -> {
                    log.error("Failed to fetch employee for project with id: [{}]: {}", projectId, ex);
                    return null;
                }))
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .toList();

        if (employeeIds.size() != employeeDtos.size()) {
            throw new ExternalServiceException("Some employee data could not be retrieved for requested project", projectId);
        }

        return employeeDtos;
    }
}

