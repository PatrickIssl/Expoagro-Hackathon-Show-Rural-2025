package com.patrickissl.springjwt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.patrickissl.springjwt.enums.TipoDocumento;
import com.patrickissl.springjwt.payload.response.DocumentoAnaliseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;

@Service
public class DocumentoAnaliseService {
    private static final Logger logger = LoggerFactory.getLogger(DocumentoAnaliseService.class);
    
    @Autowired
    private OCRService ocrService;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    @Value("${openai.api.key}")
    private String apiKey;

    public DocumentoAnaliseService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public DocumentoAnaliseResponse analisarDocumento(MultipartFile arquivo) {
        try {
            // Converter MultipartFile para File
            File tempFile = File.createTempFile("doc-", arquivo.getOriginalFilename());
            arquivo.transferTo(tempFile);

            // Extrair texto com OCR
            String textoExtraido = ocrService.extractTextFromImage(tempFile);
            
            // Limpar o arquivo temporário
            tempFile.delete();

            // Analisar o texto com ChatGPT
            return analisarTextoComGPT(textoExtraido);

        } catch (Exception e) {
            logger.error("Erro ao processar documento: {}", e.getMessage());
            throw new RuntimeException("Erro ao processar documento: " + e.getMessage());
        }
    }

    private DocumentoAnaliseResponse analisarTextoComGPT(String texto) {
        try {
            String prompt = String.format("""
                Analise o seguinte texto e identifique se é um dos seguintes documentos:
                1. NR (Norma Regulamentadora)
                2. ASO (Atestado de Saúde Ocupacional)
                3. Ficha de EPI

                Retorne um JSON com:
                {
                    "tipoDocumento": "NR" ou "ASO" ou "FICHA_EPI" ou "DESCONHECIDO",
                    "numero": "número da NR (se aplicável)",
                    "isValid": true/false (se o documento parece válido),
                    "datasEncontradas": ["lista", "de", "datas", "encontradas"],
                    "nomeColaborador": "nome do colaborador (se houver)",
                    "empresa": "nome da empresa (se houver)",
                    "detalhesAdicionais": "informações relevantes específicas do tipo de documento"
                }

                Texto do documento:
                %s

                Responda apenas com o JSON, sem explicações adicionais.
                """, texto);

            // Preparar a requisição para o ChatGPT
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4");
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 1000);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", """
                    Você é um especialista em documentos de segurança do trabalho.
                    Sua função é analisar e classificar documentos como NR, ASO ou Ficha de EPI.
                    Seja preciso na identificação do tipo de documento e extraia todas as informações relevantes.
                    """
            ));
            messages.add(Map.of(
                "role", "user",
                "content", prompt
            ));
            requestBody.put("messages", messages);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Fazer a requisição
            ResponseEntity<String> response = restTemplate.postForEntity(
                OPENAI_API_URL,
                request,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());
                String content = jsonResponse
                    .get("choices")
                    .get(0)
                    .get("message")
                    .get("content")
                    .asText();

                DocumentoAnaliseResponse analise = objectMapper.readValue(content, DocumentoAnaliseResponse.class);
                analise.setTextoExtraido(texto);
                return analise;
            }

            throw new RuntimeException("Erro na resposta da API do ChatGPT");

        } catch (Exception e) {
            logger.error("Erro ao analisar texto com GPT: {}", e.getMessage());
            throw new RuntimeException("Erro ao analisar documento: " + e.getMessage());
        }
    }
} 