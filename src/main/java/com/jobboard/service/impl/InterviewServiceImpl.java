package com.jobboard.service.impl;

import com.jobboard.dto.request.InterviewFeedbackRequest;
import com.jobboard.dto.request.InterviewRequest;
import com.jobboard.dto.response.InterviewResponse;
import com.jobboard.entity.Application;
import com.jobboard.entity.ApplicationStatus;
import com.jobboard.entity.Interview;
import com.jobboard.exception.InvalidStatusTransitionException;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.ApplicationRepository;
import com.jobboard.repository.InterviewRepository;
import com.jobboard.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;

    @Override
    public InterviewResponse schedule(InterviewRequest request) {
        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + request.getApplicationId()));

        // An interview only makes sense once the application has progressed to the
        // INTERVIEW stage. This mirrors the same status-workflow rule the Application
        // side enforces, so the two don't drift out of sync.
        if (application.getStatus() != ApplicationStatus.INTERVIEW) {
            throw new InvalidStatusTransitionException(
                    "Cannot schedule an interview for an application in status " + application.getStatus() +
                            ". Move the application to INTERVIEW status first."
            );
        }

        Interview interview = Interview.builder()
                .application(application)
                .scheduledAt(request.getScheduledAt())
                .mode(request.getMode())
                .interviewerName(request.getInterviewerName())
                .build();

        return toResponse(interviewRepository.save(interview));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getByApplication(Long applicationId) {
        return interviewRepository.findByApplication_Id(applicationId).stream().map(this::toResponse).toList();
    }

    @Override
    public InterviewResponse addFeedback(Long interviewId, InterviewFeedbackRequest request) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + interviewId));
        interview.setFeedback(request.getFeedback());
        return toResponse(interviewRepository.save(interview));
    }

    private InterviewResponse toResponse(Interview interview) {
        return InterviewResponse.builder()
                .id(interview.getId())
                .applicationId(interview.getApplication().getId())
                .scheduledAt(interview.getScheduledAt())
                .mode(interview.getMode())
                .interviewerName(interview.getInterviewerName())
                .feedback(interview.getFeedback())
                .build();
    }
}
