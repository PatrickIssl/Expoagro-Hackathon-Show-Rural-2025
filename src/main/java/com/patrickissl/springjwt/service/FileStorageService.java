package com.patrickissl.springjwt.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadFile(MultipartFile file, Long userId);
    void deleteFile(String fileUrl);
} 