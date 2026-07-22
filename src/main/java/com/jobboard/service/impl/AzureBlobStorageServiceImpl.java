package com.jobboard.service.impl;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.jobboard.exception.FileStorageException;
import com.jobboard.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AzureBlobStorageServiceImpl implements StorageService {

    private final BlobContainerClient blobContainerClient;

    @Override
    public String upload(MultipartFile file, String desiredFileNamePrefix) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Cannot upload an empty file");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }

        String blobName = (desiredFileNamePrefix != null ? desiredFileNamePrefix + "-" : "")
                + UUID.randomUUID() + extension;

        try (InputStream inputStream = file.getInputStream()) {
            BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
            blobClient.upload(inputStream, file.getSize(), true);
            return blobClient.getBlobUrl();
        } catch (IOException e) {
            throw new FileStorageException("Failed to upload file to Azure Blob Storage: " + originalFilename, e);
        } catch (Exception e) {
            // Catches Azure SDK's BlobStorageException / connectivity failures
            throw new FileStorageException("Azure Blob Storage error while uploading: " + originalFilename, e);
        }
    }

    @Override
    public void delete(String fileReference) {
        if (fileReference == null || fileReference.isBlank()) {
            return;
        }
        try {
            String blobName = fileReference.substring(fileReference.lastIndexOf('/') + 1);
            BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
            blobClient.deleteIfExists();
        } catch (Exception e) {
            throw new FileStorageException("Failed to delete file from Azure Blob Storage: " + fileReference, e);
        }
    }
}
