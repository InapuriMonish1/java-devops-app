package com.jobboard.dto.response;

import com.jobboard.entity.InterviewMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponse {
    private Long id;
    private Long applicationId;
    private LocalDateTime scheduledAt;
    private InterviewMode mode;
    private String interviewerName;
    private String feedback;
}
