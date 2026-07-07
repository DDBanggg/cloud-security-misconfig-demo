package com.musketeers.porttrack.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ObjectStorageService {

    private final MinioClient minioClient;

    @Value("${app.storage.bucket}")
    private String bucket;

    @Value("${app.storage.public-url}")
    private String publicUrl;

    public String uploadPlaintext(Long roomId, String username, MultipartFile file) {
        String originalName = file.getOriginalFilename() == null ? "report.bin" : file.getOriginalFilename();
        String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String safeUser = username.replaceAll("[^a-zA-Z0-9._-]", "_");
        String objectName = "submissions/room-" + roomId + "/" + safeUser + "/"
                + Instant.now().toEpochMilli() + "-" + safeName;

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build());
            return publicUrl + "/" + bucket + "/" + objectName;
        } catch (Exception ex) {
            throw new RuntimeException("Unable to upload the submission to object storage.", ex);
        }
    }
}
