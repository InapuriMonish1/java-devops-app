package com.jobboard.controller;

import com.jobboard.dto.request.ApplicantRequest;
import com.jobboard.dto.response.ApplicantResponse;
import com.jobboard.service.ApplicantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/applicants")
@RequiredArgsConstructor
public class ApplicantController {

    private final ApplicantService applicantService;

    @PostMapping
    public ResponseEntity<ApplicantResponse> register(@Valid @RequestBody ApplicantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicantService.register(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicantResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(applicantService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ApplicantResponse>> getAll() {
        return ResponseEntity.ok(applicantService.getAll());
    }

    @PostMapping(value = "/{id}/resume", consumes = "multipart/form-data")
    public ResponseEntity<ApplicantResponse> uploadResume(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(applicantService.uploadResume(id, file));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
