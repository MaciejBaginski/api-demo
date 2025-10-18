package com.codetask.model.dto;

import java.time.LocalDate;

public record EmployeeDto(Long id, String name, String surname, LocalDate hiringDate, String role) {
}
