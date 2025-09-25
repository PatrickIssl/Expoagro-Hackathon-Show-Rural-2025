package com.patrickissl.springjwt.payload.request;

import com.patrickissl.springjwt.models.enums.ASOType;
import com.patrickissl.springjwt.models.enums.CertificateType;
import com.patrickissl.springjwt.models.enums.EPIType;
import com.patrickissl.springjwt.models.enums.NRType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CertificateRequest {
    @NotNull
    private CertificateType type;

    private NRType nrType;
    private EPIType epiType;
    private ASOType asoType;

    @NotNull
    private LocalDateTime validFrom;

    @NotNull
    private LocalDateTime validUntil;

    private String observations;
} 