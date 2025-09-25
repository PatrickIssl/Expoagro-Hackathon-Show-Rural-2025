package com.patrickissl.springjwt.payload.response;

import com.patrickissl.springjwt.models.entitys.StoredFile;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileResponse {
    private Long id;
    private String fileName;
    private String fileUrl;
    private String contentType;
    private LocalDateTime uploadDate;

    public static FileResponse fromEntity(StoredFile storedFile) {
        FileResponse response = new FileResponse();
        response.setId(storedFile.getId());
        response.setFileName(storedFile.getFileName());
        response.setFileUrl(storedFile.getFileUrl());
        response.setContentType(storedFile.getContentType());
        response.setUploadDate(storedFile.getUploadDate());
        return response;
    }
} 