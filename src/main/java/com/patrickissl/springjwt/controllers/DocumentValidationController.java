package com.patrickissl.springjwt.controllers;

import com.patrickissl.springjwt.payload.response.DocumentValidationResponse;
import com.patrickissl.springjwt.service.ChatGPTService;
import com.patrickissl.springjwt.service.OCRService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/validate")
public class DocumentValidationController {
    private static final Logger logger = LoggerFactory.getLogger(DocumentValidationController.class);

    @Autowired
    private OCRService ocrService;

    @Autowired
    private ChatGPTService chatGPTService;

    @PostMapping("/document")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> validateDocument(@RequestParam("file") MultipartFile file) {
        try {
            // Criar arquivo temporário
            File tempFile = File.createTempFile("doc-", file.getOriginalFilename());
            file.transferTo(tempFile);

            // Processar OCR
            logger.info("Iniciando processamento OCR do arquivo: {}", file.getOriginalFilename());
            String extractedText = ocrService.extractTextFromImage(tempFile);
            
            // Limpar arquivo temporário
            tempFile.delete();

            if (extractedText == null || extractedText.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Não foi possível extrair texto do documento"
                ));
            }

            // Validar com ChatGPT
            logger.info("Enviando texto para validação do ChatGPT");
            DocumentValidationResponse validation = chatGPTService.validateDocument(extractedText);

            // Criar resposta combinada
            Map<String, Object> response = new HashMap<>();
            response.put("textoExtraido", extractedText);
            response.put("validacao", validation);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Erro ao processar documento: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Erro ao processar documento: " + e.getMessage()
            ));
        }
    }
} 