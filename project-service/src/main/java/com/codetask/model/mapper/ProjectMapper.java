package com.codetask.model.mapper;

import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.dto.ProjectDto;
import com.codetask.model.entity.Project;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    public ProjectDto toDto(Project project, List<EmployeeDto> employeeDtoList) {
        return new ProjectDto(project.getId(), project.getName(), employeeDtoList);

    }
}
