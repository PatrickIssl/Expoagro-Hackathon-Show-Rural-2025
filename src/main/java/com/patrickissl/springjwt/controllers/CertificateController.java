package com.patrickissl.springjwt.controllers;

import com.patrickissl.springjwt.models.entitys.Certificate;
import com.patrickissl.springjwt.models.entitys.StoredFile;
import com.patrickissl.springjwt.models.entitys.User;
import com.patrickissl.springjwt.models.enums.CertificateType;
import com.patrickissl.springjwt.payload.request.CertificateRequest;
import com.patrickissl.springjwt.payload.response.CertificateResponse;
import com.patrickissl.springjwt.repository.CertificateRepository;
import com.patrickissl.springjwt.repository.StoredFileRepository;
import com.patrickissl.springjwt.repository.UserRepository;
import com.patrickissl.springjwt.payload.response.MessageResponse;
import com.patrickissl.springjwt.config.exceptions.DuplicateFileException;
import com.patrickissl.springjwt.config.exceptions.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StoredFileRepository storedFileRepository;

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> getAllCertificates(@RequestParam Long userId) {
        try {
            if (!userRepository.existsById(userId)) {
                throw new ResourceNotFoundException("Usuário não encontrado");
            }

            List<Certificate> certificates = certificateRepository.findByUserId(userId);
            List<CertificateResponse> response = certificates.stream()
                    .map(CertificateResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao buscar certificados: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> getCertificate(@PathVariable Long id) {
        try {
            Certificate certificate = certificateRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Certificado não encontrado"));
            return ResponseEntity.ok(CertificateResponse.fromEntity(certificate));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao buscar certificado: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> createCertificate(
            @RequestParam Long userId,
            @RequestParam Long fileId,
            @Valid @RequestBody CertificateRequest certificateRequest) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

            StoredFile storedFile = storedFileRepository.findById(fileId)
                    .orElseThrow(() -> new ResourceNotFoundException("Arquivo não encontrado"));

            // Verifica se o arquivo já está associado a um certificado
            if (certificateRepository.findByStoredFileId(fileId).isPresent()) {
                throw new DuplicateFileException("Este arquivo já está associado a um certificado");
            }

            Certificate certificate = new Certificate();
            certificate.setType(certificateRequest.getType());
            certificate.setNrType(certificateRequest.getNrType());
            certificate.setEpiType(certificateRequest.getEpiType());
            certificate.setAsoType(certificateRequest.getAsoType());
            certificate.setValidFrom(certificateRequest.getValidFrom());
            certificate.setValidUntil(certificateRequest.getValidUntil());
            certificate.setObservations(certificateRequest.getObservations());
            certificate.setUser(user);
            certificate.setStoredFile(storedFile);

            Certificate savedCertificate = certificateRepository.save(certificate);
            return ResponseEntity.ok(CertificateResponse.fromEntity(savedCertificate));
        } catch (ResourceNotFoundException | DuplicateFileException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao criar certificado: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> updateCertificate(
            @PathVariable Long id,
            @Valid @RequestBody CertificateRequest certificateRequest) {
        try {
            Certificate certificate = certificateRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Certificado não encontrado"));

            certificate.setType(certificateRequest.getType());
            certificate.setNrType(certificateRequest.getNrType());
            certificate.setEpiType(certificateRequest.getEpiType());
            certificate.setAsoType(certificateRequest.getAsoType());
            certificate.setValidFrom(certificateRequest.getValidFrom());
            certificate.setValidUntil(certificateRequest.getValidUntil());
            certificate.setObservations(certificateRequest.getObservations());

            Certificate updatedCertificate = certificateRepository.save(certificate);
            return ResponseEntity.ok(CertificateResponse.fromEntity(updatedCertificate));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao atualizar certificado: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> deleteCertificate(@PathVariable Long id) {
        try {
            if (!certificateRepository.existsById(id)) {
                throw new ResourceNotFoundException("Certificado não encontrado");
            }

            certificateRepository.deleteById(id);
            return ResponseEntity.ok(new MessageResponse("Certificado deletado com sucesso"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao deletar certificado: " + e.getMessage()));
        }
    }

    @GetMapping("/by-type")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> getCertificatesByType(
            @RequestParam Long userId,
            @RequestParam CertificateType type) {
        try {
            // Verifica se o usuário existe
            if (!userRepository.existsById(userId)) {
                throw new ResourceNotFoundException("Usuário não encontrado");
            }

            List<Certificate> certificates = certificateRepository.findByUserIdAndType(userId, type);
            List<CertificateResponse> response = certificates.stream()
                    .map(CertificateResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao buscar certificados: " + e.getMessage()));
        }
    }
} 