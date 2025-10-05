package com.aws.s3_file_upload.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file) {
        try {
            // Generate unique key (e.g., UUID_filename.ext)
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            String key = "uploads/" + fileName;  // Folder structure in S3

            // Build PutObjectRequest
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())  // Optional: Set MIME type
                    .build();

            // Upload the file
            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            // Return the S3 URL (public if bucket is public; otherwise, use presigned URL)
            return "https://" + bucketName + ".s3.amazonaws.com/" + key;
        } catch (IOException e) {
            throw new RuntimeException("Error uploading file: " + e.getMessage());
        } catch (S3Exception e) {
            throw new RuntimeException("S3 Error: " + e.awsErrorDetails().errorMessage());
        }
    }
}
