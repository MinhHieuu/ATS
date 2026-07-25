package com.example.ats.adapter.controller;

import com.example.ats.application.service.FileStorageService;
import com.example.ats.application.service.FileStorageService.LoadedFile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FileDownloadController {
    private final FileStorageService fileStorageService;

    public FileDownloadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    // Giu nguyen URL cu /uploads/{filename} nhung noi dung lay tu R2 (khong con file local).
    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<InputStreamResource> serve(@PathVariable String filename) {
        LoadedFile file = fileStorageService.load(filename);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(file.contentType());
        } catch (Exception exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(file.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(new InputStreamResource(file.stream()));
    }
}
