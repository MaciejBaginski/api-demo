package com.codetask.model.mapper;

import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    @Mapping(source = "role.name", target = "role")
    EmployeeDto toDto(Employee employee);
}
