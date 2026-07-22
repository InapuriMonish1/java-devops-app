package com.jobboard.service.impl;

import com.jobboard.dto.request.ApplicationRequest;
import com.jobboard.dto.request.ApplicationStatusUpdateRequest;
import com.jobboard.dto.response.ApplicationResponse;
import com.jobboard.dto.response.PagedResponse;
import com.jobboard.entity.Applicant;
import com.jobboard.entity.Application;
import com.jobboard.entity.ApplicationStatus;
import com.jobboard.entity.Job;
import com.jobboard.exception.DuplicateResourceException;
import com.jobboard.exception.InvalidStatusTransitionException;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.ApplicantRepository;
import com.jobboard.repository.ApplicationRepository;
import com.jobboard.repository.JobRepository;
import com.jobboard.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ApplicantRepository applicantRepository;

    // Defines the only allowed forward transitions. HIRED and REJECTED are terminal.
    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(ApplicationStatus.APPLIED, EnumSet.of(ApplicationStatus.SCREENING, ApplicationStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.SCREENING, EnumSet.of(ApplicationStatus.INTERVIEW, ApplicationStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.INTERVIEW, EnumSet.of(ApplicationStatus.OFFERED, ApplicationStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.OFFERED, EnumSet.of(ApplicationStatus.HIRED, ApplicationStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.HIRED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    @Override
    public ApplicationResponse apply(ApplicationRequest request) {
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.getJobId()));
        Applicant applicant = applicantRepository.findById(request.getApplicantId())
                .orElseThrow(() -> new ResourceNotFoundException("Applicant not found with id: " + request.getApplicantId()));

        if (applicationRepository.existsByJob_IdAndApplicant_Id(job.getId(), applicant.getId())) {
            throw new DuplicateResourceException("This applicant has already applied to this job");
        }

        Application application = Application.builder()
                .job(job)
                .applicant(applicant)
                .status(ApplicationStatus.APPLIED)
                .build();

        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getById(Long id) {
        return toResponse(findApplicationOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ApplicationResponse> getByJob(Long jobId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedDate").descending());
        Page<Application> results = applicationRepository.findByJob_Id(jobId, pageable);
        return PagedResponse.from(results.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getByApplicant(Long applicantId) {
        return applicationRepository.findByApplicant_Id(applicantId).stream().map(this::toResponse).toList();
    }

    @Override
    public ApplicationResponse updateStatus(Long id, ApplicationStatusUpdateRequest request) {
        Application application = findApplicationOrThrow(id);
        ApplicationStatus currentStatus = application.getStatus();
        ApplicationStatus newStatus = request.getStatus();

        if (currentStatus == newStatus) {
            throw new InvalidStatusTransitionException("Application is already in status " + currentStatus);
        }

        Set<ApplicationStatus> allowedNextStates = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(ApplicationStatus.class));
        if (!allowedNextStates.contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot transition application from " + currentStatus + " to " + newStatus +
                            ". Allowed next states: " + allowedNextStates
            );
        }

        application.setStatus(newStatus);
        return toResponse(applicationRepository.save(application));
    }

    private Application findApplicationOrThrow(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private ApplicationResponse toResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .applicantId(application.getApplicant().getId())
                .applicantName(application.getApplicant().getName())
                .status(application.getStatus())
                .appliedDate(application.getAppliedDate())
                .lastUpdated(application.getLastUpdated())
                .build();
    }
}
