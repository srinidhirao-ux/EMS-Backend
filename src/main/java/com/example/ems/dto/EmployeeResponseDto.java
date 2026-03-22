package com.example.ems.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class EmployeeResponseDto {
    private final String id;
    private final String name;
    private final String email;
    private final String phone;
    private final String department;
    private final String designation;
    private final BigDecimal salary;
    private final Instant createdAt;
}
