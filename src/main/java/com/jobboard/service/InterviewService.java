package com.jobboard.service;

import com.jobboard.dto.request.InterviewFeedbackRequest;
import com.jobboard.dto.request.InterviewRequest;
import com.jobboard.dto.response.InterviewResponse;

import java.util.List;

public interface InterviewService {
    InterviewResponse schedule(InterviewRequest request);
    List<InterviewResponse> getByApplication(Long applicationId);
    InterviewResponse addFeedback(Long interviewId, InterviewFeedbackRequest request);
}
