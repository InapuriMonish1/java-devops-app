package com.jobboard.controller;

import com.jobboard.dto.request.InterviewFeedbackRequest;
import com.jobboard.dto.request.InterviewRequest;
import com.jobboard.dto.response.InterviewResponse;
import com.jobboard.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping
    public ResponseEntity<InterviewResponse> schedule(@Valid @RequestBody InterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.schedule(request));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<InterviewResponse>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(interviewService.getByApplication(applicationId));
    }

    @PatchMapping("/{id}/feedback")
    public ResponseEntity<InterviewResponse> addFeedback(@PathVariable Long id, @RequestBody InterviewFeedbackRequest request) {
        return ResponseEntity.ok(interviewService.addFeedback(id, request));
    }
}
