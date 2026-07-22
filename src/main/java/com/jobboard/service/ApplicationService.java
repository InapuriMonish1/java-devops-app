package com.jobboard.service;

import com.jobboard.dto.request.ApplicationRequest;
import com.jobboard.dto.request.ApplicationStatusUpdateRequest;
import com.jobboard.dto.response.ApplicationResponse;
import com.jobboard.dto.response.PagedResponse;

import java.util.List;

public interface ApplicationService {
    ApplicationResponse apply(ApplicationRequest request);
    ApplicationResponse getById(Long id);
    PagedResponse<ApplicationResponse> getByJob(Long jobId, int page, int size);
    List<ApplicationResponse> getByApplicant(Long applicantId);
    ApplicationResponse updateStatus(Long id, ApplicationStatusUpdateRequest request);
}
