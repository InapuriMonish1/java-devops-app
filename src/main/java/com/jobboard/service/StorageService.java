package com.jobboard.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    /**
     * Uploads a file and returns a reference (URL or path) that can be persisted
     * against the Applicant record.
     */
    String upload(MultipartFile file, String desiredFileNamePrefix);

    /**
     * Deletes a previously uploaded file given the stored reference.
     */
    void delete(String fileReference);
}
