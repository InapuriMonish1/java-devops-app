package com.jobboard.dto.response;

import com.jobboard.entity.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String location;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private JobStatus status;
    private Long companyId;
    private String companyName;
    private LocalDateTime postedDate;
}
