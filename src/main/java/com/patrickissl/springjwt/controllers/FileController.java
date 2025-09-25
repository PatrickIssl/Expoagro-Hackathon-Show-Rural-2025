package com.patrickissl.springjwt.controllers;

import com.patrickissl.springjwt.models.entitys.StoredFile;
import com.patrickissl.springjwt.payload.response.MessageResponse;
import com.patrickissl.springjwt.repository.StoredFileRepository;
import com.patrickissl.springjwt.service.FileStorageService;
import com.patrickissl.springjwt.service.OCRService;

import lombok.RequiredArgsConstructor;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    private final FileStorageService fileStorageService;
    private final StoredFileRepository storedFileRepository;
    private final OCRService ocrService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Por favor selecione um arquivo para upload"));
            }

            if (!file.getContentType().startsWith("image/")) {
                return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Apenas imagens são permitidas"));
            }

            String fileUrl = fileStorageService.uploadFile(file, userId);
            StoredFile storedFile = storedFileRepository.findByFileUrl(fileUrl)
                    .orElseThrow(() -> new RuntimeException("Arquivo não encontrado após upload"));

            return ResponseEntity.ok(Map.of(
                "fileUrl", fileUrl,
                "fileId", storedFile.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity
                .badRequest()
                .body(new MessageResponse("Erro ao fazer upload do arquivo: " + e.getMessage()));
        }
    }

    @DeleteMapping
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteFile(@RequestParam("fileUrl") String fileUrl) {
        try {
            fileStorageService.deleteFile(fileUrl);
            return ResponseEntity.ok(new MessageResponse("Arquivo deletado com sucesso"));
        } catch (Exception e) {
            return ResponseEntity
                .badRequest()
                .body(new MessageResponse("Erro ao deletar arquivo: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    public ResponseEntity<?> extractText(@RequestParam("file") MultipartFile file) {
        File tempFile = null;
        try {
            logger.info("Iniciando processamento do arquivo: {}", file.getOriginalFilename());

            // Verificar se o arquivo foi enviado
            if (file == null || file.isEmpty()) {
                return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Por favor, selecione um arquivo para upload"));
            }

            // Verificar o tipo do arquivo
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("O arquivo deve ser uma imagem (PNG, JPEG, etc)"));
            }

            // Verificar tamanho do arquivo
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB
                return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("O arquivo é muito grande. Tamanho máximo: 10MB"));
            }

            // Criar arquivo temporário com extensão correta
            String extension = contentType.substring(contentType.lastIndexOf("/") + 1);
            tempFile = File.createTempFile("ocr-", "." + extension);
            file.transferTo(tempFile);

            logger.info("Arquivo salvo temporariamente em: {}", tempFile.getAbsolutePath());

            // Extrair texto
            String text = ocrService.extractTextFromImage(tempFile);

            // Verificar se o texto foi extraído com sucesso
            if (text == null || text.trim().isEmpty()) {
                return ResponseEntity
                    .ok()
                    .body(Map.of(
                        "success", false,
                        "message", "Nenhum texto foi encontrado na imagem",
                        "text", ""
                    ));
            }

            // Retornar o texto extraído
            return ResponseEntity
                .ok()
                .body(Map.of(
                    "success", true,
                    "message", "Texto extraído com sucesso",
                    "text", text,
                    "characterCount", text.length(),
                    "lineCount", text.split("\n").length
                ));

        } catch (MultipartException e) {
            logger.error("Erro ao processar upload do arquivo: {}", e.getMessage());
            return ResponseEntity
                .badRequest()
                .body(new MessageResponse("Erro ao fazer upload do arquivo. Por favor, tente novamente."));
        } catch (IOException e) {
            logger.error("Erro ao salvar arquivo temporário: {}", e.getMessage());
            return ResponseEntity
                .badRequest()
                .body(new MessageResponse("Erro ao processar o arquivo. Por favor, tente novamente."));
        } catch (Exception e) {
            logger.error("Erro ao processar OCR: {}", e.getMessage());
            return ResponseEntity
                .badRequest()
                .body(Map.of(
                    "success", false,
                    "message", "Erro ao processar a imagem: " + e.getMessage(),
                    "error", e.getClass().getSimpleName()
                ));
        } finally {
            // Limpar o arquivo temporário
            if (tempFile != null && tempFile.exists()) {
                if (!tempFile.delete()) {
                    logger.warn("Não foi possível deletar o arquivo temporário: {}", tempFile.getAbsolutePath());
                }
            }
        }
    }
} 