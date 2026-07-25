package com.example.ats.application.service;

import com.example.ats.domain.exception.ResourceNotFoundException;
import com.example.ats.infrastructure.config.R2Properties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    private final S3Client s3Client;
    private final String bucket;

    public FileStorageService(S3Client s3Client, R2Properties properties) {
        this.s3Client = s3Client;
        this.bucket = properties.bucket();
    }

    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            return "";
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "file" : file.getOriginalFilename()
        );
        String extension = getExtension(originalName);
        String storedName = UUID.randomUUID() + extension;
        String contentType = file.getContentType() != null ? file.getContentType() : DEFAULT_CONTENT_TYPE;

        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(storedName)
                    .contentType(contentType)
                    .build();
            s3Client.putObject(request, RequestBody.fromInputStream(inputStream, file.getSize()));
        } catch (Exception exception) {
            throw new FileStorageException("Could not store uploaded file", exception);
        }

        return storedName;
    }

    // Doc object tu R2 de stream ve client. Caller chiu trach nhiem dong stream.
    public LoadedFile load(String filename) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(filename)
                    .build();
            // getObject tra ve ca stream lan metadata trong mot lan goi.
            ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(request);
            GetObjectResponse metadata = stream.response();
            String contentType = metadata.contentType() != null ? metadata.contentType() : DEFAULT_CONTENT_TYPE;
            long size = metadata.contentLength() != null ? metadata.contentLength() : 0L;
            return new LoadedFile(stream, contentType, size);
        } catch (NoSuchKeyException exception) {
            throw new ResourceNotFoundException("File not found");
        } catch (Exception exception) {
            throw new FileStorageException("Could not read uploaded file", exception);
        }
    }

    private String getExtension(String fileName) {
        int extensionIndex = fileName.lastIndexOf('.');
        return extensionIndex >= 0 ? fileName.substring(extensionIndex).toLowerCase() : "";
    }

    public record LoadedFile(InputStream stream, String contentType, long size) {
    }

    public static class FileStorageException extends RuntimeException {
        public FileStorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
