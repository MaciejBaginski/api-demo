package com.codetask.service;

import com.codetask.exception.MissingDatabaseRecordException;
import com.codetask.model.dto.EmployeeDto;
import com.codetask.model.mapper.EmployeeMapper;
import com.codetask.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    public EmployeeDto getEmployeeById(Long id) {
        return employeeRepository
                .findById(id)
                .map(employeeMapper::toDto)
                .orElseThrow( () -> new MissingDatabaseRecordException("Employee", id));
    }
}
