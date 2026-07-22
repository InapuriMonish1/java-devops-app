package com.jobboard.dto.request;

import com.jobboard.entity.InterviewMode;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewRequest {

    @NotNull(message = "applicationId is required")
    private Long applicationId;

    @NotNull(message = "scheduledAt is required")
    private LocalDateTime scheduledAt;

    @NotNull(message = "mode is required")
    private InterviewMode mode;

    private String interviewerName;
}
