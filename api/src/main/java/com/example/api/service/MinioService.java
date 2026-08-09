package com.example.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;

@Service
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucketName;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    // upload(...)
    public String upload(MultipartFile image, String imageName) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(imageName)
                            .stream(
                                    image.getInputStream(),
                                    image.getSize(),
                                    -1
                            )
                            .contentType(image.getContentType())
                            .build()
            );

            return bucketName + "/" + imageName;
        } 
        catch (Exception e) {
            throw new RuntimeException("Failed to upload image to MinIO", e);
        }
    }

    // delete
    public void delete(String imageName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(imageName)
                            .build()
            );
        } 
        catch (Exception e) {
            throw new RuntimeException("Failed to delete image from MinIO", e);
        }
    }
}