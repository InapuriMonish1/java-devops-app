package com.jobboard.service;

import com.jobboard.dto.request.JobRequest;
import com.jobboard.dto.response.JobResponse;
import com.jobboard.dto.response.PagedResponse;
import com.jobboard.entity.JobStatus;

import java.math.BigDecimal;

public interface JobService {
    JobResponse create(JobRequest request);
    JobResponse getById(Long id);
    PagedResponse<JobResponse> search(String title, String location, JobStatus status,
                                       BigDecimal minSalary, BigDecimal maxSalary,
                                       int page, int size, String sortBy, String sortDir);
    JobResponse update(Long id, JobRequest request);
    JobResponse closeJob(Long id);
    void delete(Long id);
}
