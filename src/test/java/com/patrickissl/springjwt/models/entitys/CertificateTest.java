package com.patrickissl.springjwt.models.entitys;

import com.patrickissl.springjwt.models.enums.ASOType;
import com.patrickissl.springjwt.models.enums.CertificateType;
import com.patrickissl.springjwt.models.enums.EPIType;
import com.patrickissl.springjwt.models.enums.NRType;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class CertificateTest {

    @Test
    public void testValidNRCertificate() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.NR);
        certificate.setNrType(NRType.NR10);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        // Não deve lançar exceção
        assertDoesNotThrow(() -> certificate.validateCertificateType());
    }

    @Test
    public void testValidEPICertificate() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.EPI);
        certificate.setEpiType(EPIType.CAPACETE);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        // Não deve lançar exceção
        assertDoesNotThrow(() -> certificate.validateCertificateType());
    }

    @Test
    public void testValidASOCertificate() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.ASO);
        certificate.setAsoType(ASOType.ADMISSIONAL);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        // Não deve lançar exceção
        assertDoesNotThrow(() -> certificate.validateCertificateType());
    }

    @Test
    public void testMultipleTypesSet() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.NR);
        certificate.setNrType(NRType.NR10);
        certificate.setEpiType(EPIType.CAPACETE);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> certificate.validateCertificateType()
        );
        assertEquals("Exatamente um tipo de certificado (NR, EPI ou ASO) deve ser preenchido", exception.getMessage());
    }

    @Test
    public void testIncompatibleType() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.NR);
        certificate.setEpiType(EPIType.CAPACETE);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> certificate.validateCertificateType()
        );
        assertEquals("Tipo de certificado incompatível", exception.getMessage());
    }

    @Test
    public void testNoTypeSet() {
        Certificate certificate = new Certificate();
        certificate.setType(CertificateType.NR);
        certificate.setValidFrom(LocalDateTime.now());
        certificate.setValidUntil(LocalDateTime.now().plusMonths(12));
        
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> certificate.validateCertificateType()
        );
        assertEquals("Exatamente um tipo de certificado (NR, EPI ou ASO) deve ser preenchido", exception.getMessage());
    }
} 