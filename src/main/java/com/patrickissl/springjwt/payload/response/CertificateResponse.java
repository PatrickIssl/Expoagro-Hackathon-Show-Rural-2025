package com.patrickissl.springjwt.payload.response;

import com.patrickissl.springjwt.models.entitys.Certificate;
import com.patrickissl.springjwt.models.enums.ASOType;
import com.patrickissl.springjwt.models.enums.CertificateType;
import com.patrickissl.springjwt.models.enums.EPIType;
import com.patrickissl.springjwt.models.enums.NRType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CertificateResponse {
    private Long id;
    private Long userId;
    private String username;
    private FileResponse file;
    private CertificateType type;
    private NRType nrType;
    private EPIType epiType;
    private ASOType asoType;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private String observations;

    public static CertificateResponse fromEntity(Certificate certificate) {
        CertificateResponse response = new CertificateResponse();
        response.setId(certificate.getId());
        response.setUserId(certificate.getUser().getId());
        response.setUsername(certificate.getUser().getUsername());
        response.setFile(FileResponse.fromEntity(certificate.getStoredFile()));
        response.setType(certificate.getType());
        response.setNrType(certificate.getNrType());
        response.setEpiType(certificate.getEpiType());
        response.setAsoType(certificate.getAsoType());
        response.setValidFrom(certificate.getValidFrom());
        response.setValidUntil(certificate.getValidUntil());
        response.setObservations(certificate.getObservations());
        return response;
    }
} 