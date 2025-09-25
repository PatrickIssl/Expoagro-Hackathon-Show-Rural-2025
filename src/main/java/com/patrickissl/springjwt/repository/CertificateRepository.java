package com.patrickissl.springjwt.repository;

import com.patrickissl.springjwt.models.entitys.Certificate;
import com.patrickissl.springjwt.models.enums.CertificateType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByUserId(Long userId);
    List<Certificate> findByUserIdAndType(Long userId, CertificateType type);
    Optional<Certificate> findByStoredFileId(Long fileId);
} 