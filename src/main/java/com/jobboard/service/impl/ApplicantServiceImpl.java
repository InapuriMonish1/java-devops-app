package com.jobboard.service.impl;

import com.jobboard.dto.request.ApplicantRequest;
import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.entity.Applicant;
import com.jobboard.exception.DuplicateResourceException;
import com.jobboard.exception.ResourceNotFoundException;
import com.jobboard.repository.ApplicantRepository;
import com.jobboard.service.ApplicantService;
import com.jobboard.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicantServiceImpl implements ApplicantService {

    private final ApplicantRepository applicantRepository;
    private final StorageService storageService;

    @Override
    public ApplicantResponse register(ApplicantRequest request) {
        if (applicantRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An applicant with email " + request.getEmail() + " already exists");
        }

        Applicant applicant = Applicant.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        return toResponse(applicantRepository.save(applicant));
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicantResponse getById(Long id) {
        return toResponse(findApplicantOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicantResponse> getAll() {
        return applicantRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ApplicantResponse uploadResume(Long applicantId, MultipartFile file) {
        Applicant applicant = findApplicantOrThrow(applicantId);

        // Replace any previously uploaded resume so we don't orphan blobs in storage.
        if (applicant.getResumeFilePath() != null) {
            storageService.delete(applicant.getResumeFilePath());
        }

        String storedReference = storageService.upload(file, "resume-applicant-" + applicantId);
        applicant.setResumeFilePath(storedReference);

        return toResponse(applicantRepository.save(applicant));
    }

    @Override
    public void delete(Long id) {
        Applicant applicant = findApplicantOrThrow(id);
        if (applicant.getResumeFilePath() != null) {
            storageService.delete(applicant.getResumeFilePath());
        }
        applicantRepository.delete(applicant);
    }

    private Applicant findApplicantOrThrow(Long id) {
        return applicantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Applicant not found with id: " + id));
    }

    private ApplicantResponse toResponse(Applicant applicant) {
        return ApplicantResponse.builder()
                .id(applicant.getId())
                .name(applicant.getName())
                .email(applicant.getEmail())
                .phone(applicant.getPhone())
                .resumeFilePath(applicant.getResumeFilePath())
                .createdAt(applicant.getCreatedAt())
                .build();
    }
}
