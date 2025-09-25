package com.patrickissl.springjwt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.patrickissl.springjwt.payload.response.DocumentValidationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChatGPTService {
    private static final Logger logger = LoggerFactory.getLogger(ChatGPTService.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    @Value("${openai.api.key}")
    private String apiKey;

    public ChatGPTService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public DocumentValidationResponse validateDocument(String documentText) {
        try {
            // Preparar o prompt para o ChatGPT
            String prompt = String.format("""
                Analise o seguinte texto de um certificado e retorne um JSON com as seguintes informações:
                1. nomeCurso: Nome do curso mencionado no certificado
                2. isValid: true se o certificado parecer válido, false caso contrário
                3. datasInformadas: array com todas as datas mencionadas no documento
                4. mensagem: explicação sobre a validação

                Texto do certificado:
                %s

                Responda apenas com o JSON, sem explicações adicionais.
                """, documentText);

            // Preparar a requisição para a API do ChatGPT
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4"); // ou "gpt-3.5-turbo" para um modelo mais econômico
            requestBody.put("temperature", 0.3); // Menor temperatura para respostas mais consistentes
            requestBody.put("max_tokens", 500);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", "Você é um especialista em validação de certificados. Sua função é analisar certificados e retornar informações estruturadas sobre eles."
            ));
            messages.add(Map.of(
                "role", "user",
                "content", prompt
            ));
            requestBody.put("messages", messages);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Fazer a requisição para a API do ChatGPT
            ResponseEntity<String> response = restTemplate.postForEntity(
                OPENAI_API_URL,
                request,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                // Processar a resposta
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());
                String content = jsonResponse
                    .get("choices")
                    .get(0)
                    .get("message")
                    .get("content")
                    .asText();

                // Converter a resposta do ChatGPT para nosso objeto
                return objectMapper.readValue(content, DocumentValidationResponse.class);
            }

            logger.error("Erro na resposta da API do ChatGPT: {}", response.getBody());
            throw new RuntimeException("Erro ao validar documento com ChatGPT");

        } catch (Exception e) {
            logger.error("Erro ao processar validação do documento: {}", e.getMessage());
            return new DocumentValidationResponse(
                null,
                false,
                Collections.emptyList(),
                "Erro ao processar a validação: " + e.getMessage()
            );
        }
    }
} 