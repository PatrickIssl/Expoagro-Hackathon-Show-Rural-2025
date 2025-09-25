package com.patrickissl.springjwt.service;

import com.patrickissl.springjwt.models.entitys.StoredFile;
import com.patrickissl.springjwt.models.entitys.User;
import com.patrickissl.springjwt.repository.StoredFileRepository;
import com.patrickissl.springjwt.repository.UserRepository;
import com.patrickissl.springjwt.service.exception.FileStorageException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ObjectStorageService implements FileStorageService {

    private final S3Client s3Client;
    private final StoredFileRepository storedFileRepository;
    private final UserRepository userRepository;

    @Value("${scaleway.bucket}")
    private String bucketName;

    @Override
    public String uploadFile(MultipartFile file, Long userId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

            String fileName = generateUniqueFileName(file.getOriginalFilename());

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest,
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            String fileUrl = String.format("https://%s.s3.nl-ams.scw.cloud/%s", bucketName, fileName);

            StoredFile storedFile = new StoredFile();
            storedFile.setUser(user);
            storedFile.setFileName(file.getOriginalFilename());
            storedFile.setFileUrl(fileUrl);
            storedFile.setContentType(file.getContentType());
            storedFileRepository.save(storedFile);

            return fileUrl;
        } catch (IOException e) {
            throw new FileStorageException("Falha ao fazer upload do arquivo", e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        StoredFile storedFile = storedFileRepository.findByFileUrl(fileUrl)
            .orElseThrow(() -> new RuntimeException("Arquivo não encontrado"));

        String fileName = extractFileNameFromUrl(fileUrl);
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.deleteObject(deleteObjectRequest);
        storedFileRepository.delete(storedFile);
    }

    private String generateUniqueFileName(String originalFileName) {
        return UUID.randomUUID().toString() + "_" + originalFileName;
    }

    private String extractFileNameFromUrl(String fileUrl) {
        return fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
    }
} 