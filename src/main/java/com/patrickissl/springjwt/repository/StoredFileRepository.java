package com.patrickissl.springjwt.repository;

import com.patrickissl.springjwt.models.entitys.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
    List<StoredFile> findByUserId(Long userId);
    Optional<StoredFile> findByFileUrl(String fileUrl);
} 