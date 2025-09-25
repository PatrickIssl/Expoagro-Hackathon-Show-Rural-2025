package com.patrickissl.springjwt.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;
import org.json.JSONArray;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

@Service
public class OCRService {
    private static final Logger logger = LoggerFactory.getLogger(OCRService.class);
    private final RestTemplate restTemplate;
    private static final String OCR_API_ENDPOINT = "https://api.ocr.space/parse/image";
    
    @Value("${ocr.space.apikey}")
    private String apiKey;

    public OCRService() {
        this.restTemplate = new RestTemplate();
    }

    public String extractTextFromImage(File imageFile) {
        try {
            logger.info("Iniciando extração de texto da imagem: {}", imageFile.getName());

            // Converter imagem para Base64
            byte[] fileContent = Files.readAllBytes(imageFile.toPath());
            String base64Image = Base64.getEncoder().encodeToString(fileContent);

            // Preparar os headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("apikey", apiKey);

            // Preparar o body
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("base64Image", "data:image/jpeg;base64," + base64Image);
            body.add("language", "por");
            body.add("isOverlayRequired", "false");
            body.add("detectOrientation", "true");
            body.add("scale", "true");
            body.add("OCREngine", "2"); // Usando o motor OCR mais preciso

            // Fazer a requisição
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                OCR_API_ENDPOINT,
                requestEntity,
                String.class
            );

            // Processar a resposta
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject jsonResponse = new JSONObject(response.getBody());
                JSONArray parsedResults = jsonResponse.getJSONArray("ParsedResults");
                
                if (parsedResults.length() > 0) {
                    String extractedText = parsedResults.getJSONObject(0).getString("ParsedText");
                    return cleanExtractedText(extractedText);
                }
            }

            logger.error("Erro na resposta da API OCR: {}", response.getBody());
            throw new RuntimeException("Erro ao processar OCR");

        } catch (Exception e) {
            logger.error("Erro ao processar OCR: {}", e.getMessage());
            throw new RuntimeException("Erro ao processar OCR: " + e.getMessage(), e);
        }
    }

    private String cleanExtractedText(String text) {
        if (text == null) return "";
        
        return text
            .replaceAll("\\s+", " ")
            .replaceAll("(?m)^\\s+|\\s+$", "")
            .replaceAll("\\n\\s*\\n", "\n")
            .replaceAll("(\\d{2})[.\\s]?(\\d{3})[.\\s]?(\\d{3})[/\\s]?(\\d{4})-?(\\d{2})", "$1.$2.$3/$4-$5")
            .replaceAll("(\\d{1,2})\\s+de\\s+(janeiro|fevereiro|março|abril|maio|junho|julho|agosto|setembro|outubro|novembro|dezembro)\\s+de\\s+(\\d{4})", 
                       "$1 de $2 de $3")
            .trim();
    }
}
