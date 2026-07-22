package com.jobboard.service;

import com.jobboard.dto.request.ApplicantRequest;
import com.jobboard.dto.response.ApplicantResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ApplicantService {
    ApplicantResponse register(ApplicantRequest request);
    ApplicantResponse getById(Long id);
    List<ApplicantResponse> getAll();
    ApplicantResponse uploadResume(Long applicantId, MultipartFile file);
    void delete(Long id);
}
