package com.aws.s3_file_upload.controller;

import com.aws.s3_file_upload.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")  // Optional: Allow CORS for frontend testing
public class FileUploadController {

    @Autowired
    private S3Service s3Service;

    @PostMapping("/file")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return new ResponseEntity<>("Please select a file!", HttpStatus.BAD_REQUEST);
        }

        // Validate file type/size if needed (e.g., only images, max 10MB)
        if (!file.getContentType().startsWith("image/")) {
            return new ResponseEntity<>("Only image files are allowed!", HttpStatus.BAD_REQUEST);
        }
        if (file.getSize() > 10 * 1024 * 1024) {  // 10MB limit
            return new ResponseEntity<>("File too large!", HttpStatus.BAD_REQUEST);
        }

        try {
            String fileUrl = s3Service.uploadFile(file);
            return new ResponseEntity<>("File uploaded successfully: " + fileUrl, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error uploading file: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}