package com.patrickissl.springjwt.models.entitys;

import com.patrickissl.springjwt.models.enums.CertificateType;
import com.patrickissl.springjwt.models.enums.ASOType;
import com.patrickissl.springjwt.models.enums.NRType;
import com.patrickissl.springjwt.models.enums.EPIType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "certificates")
public class Certificate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "stored_file_id", nullable = false)
    private StoredFile storedFile;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CertificateType type;

    @Enumerated(EnumType.STRING)
    private NRType nrType;

    @Enumerated(EnumType.STRING)
    private EPIType epiType;

    @Enumerated(EnumType.STRING)
    private ASOType asoType;

    @Column(nullable = false)
    private LocalDateTime validFrom;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    private String observations;

    @PrePersist
    @PreUpdate
    public void validateCertificateType() {
        int filledTypes = 0;
        if (nrType != null) filledTypes++;
        if (epiType != null) filledTypes++;
        if (asoType != null) filledTypes++;

        if (filledTypes != 1) {
            throw new IllegalStateException("Exatamente um tipo de certificado (NR, EPI ou ASO) deve ser preenchido");
        }

        // Validar se o tipo enum corresponde ao tipo preenchido
        if (nrType != null && type != CertificateType.NR) {
            throw new IllegalStateException("Tipo de certificado incompatível");
        }
        if (epiType != null && type != CertificateType.EPI) {
            throw new IllegalStateException("Tipo de certificado incompatível");
        }
        if (asoType != null && type != CertificateType.ASO) {
            throw new IllegalStateException("Tipo de certificado incompatível");
        }
    }
} 