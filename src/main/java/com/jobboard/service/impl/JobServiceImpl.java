package com.jobboard.service.impl;

import com.jobboard.dto.request.JobRequest;
import com.jobboard.dto.response.JobResponse;
import com.jobboard.dto.response.PagedResponse;
import com.jobboard.entity.Company;
import com.jobboard.entity.Job;
import com.jobboard.entity.JobStatus;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.CompanyRepository;
import com.jobboard.repository.JobRepository;
import com.jobboard.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    @Override
    public JobResponse create(JobRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + request.getCompanyId()));

        Job job = Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .location(request.getLocation())
                .minSalary(request.getMinSalary())
                .maxSalary(request.getMaxSalary())
                .status(JobStatus.OPEN)
                .company(company)
                .build();

        return toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        return toResponse(findJobOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JobResponse> search(String title, String location, JobStatus status,
                                              BigDecimal minSalary, BigDecimal maxSalary,
                                              int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Job> results = jobRepository.search(
                blankToNull(title), blankToNull(location), status, minSalary, maxSalary, pageable
        );

        return PagedResponse.from(results.map(this::toResponse));
    }

    @Override
    public JobResponse update(Long id, JobRequest request) {
        Job job = findJobOrThrow(id);

        if (!job.getCompany().getId().equals(request.getCompanyId())) {
            Company company = companyRepository.findById(request.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + request.getCompanyId()));
            job.setCompany(company);
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setLocation(request.getLocation());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());

        return toResponse(jobRepository.save(job));
    }

    @Override
    public JobResponse closeJob(Long id) {
        Job job = findJobOrThrow(id);
        job.setStatus(JobStatus.CLOSED);
        return toResponse(jobRepository.save(job));
    }

    @Override
    public void delete(Long id) {
        Job job = findJobOrThrow(id);
        jobRepository.delete(job);
    }

    private Job findJobOrThrow(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .location(job.getLocation())
                .minSalary(job.getMinSalary())
                .maxSalary(job.getMaxSalary())
                .status(job.getStatus())
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getName())
                .postedDate(job.getPostedDate())
                .build();
    }
}
