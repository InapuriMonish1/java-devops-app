package com.jobboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    private String description;

    private String requirements;

    private String location;

    @PositiveOrZero(message = "Minimum salary cannot be negative")
    private BigDecimal minSalary;

    @PositiveOrZero(message = "Maximum salary cannot be negative")
    private BigDecimal maxSalary;

    @NotNull(message = "companyId is required")
    private Long companyId;
}
