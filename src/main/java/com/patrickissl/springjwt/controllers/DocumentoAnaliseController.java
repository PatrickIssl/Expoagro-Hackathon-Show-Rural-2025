package com.patrickissl.springjwt.controllers;

import com.patrickissl.springjwt.payload.response.DocumentoAnaliseResponse;
import com.patrickissl.springjwt.service.DocumentoAnaliseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/documentos")
public class DocumentoAnaliseController {

    @Autowired
    private DocumentoAnaliseService documentoAnaliseService;

    @PostMapping("/analisar")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<DocumentoAnaliseResponse> analisarDocumento(
            @RequestParam("arquivo") MultipartFile arquivo) {
        try {
            DocumentoAnaliseResponse analise = documentoAnaliseService.analisarDocumento(arquivo);
            return ResponseEntity.ok(analise);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 