package com.patrickissl.springjwt.controllers;

import com.patrickissl.springjwt.models.entitys.Advertencia;
import com.patrickissl.springjwt.models.entitys.User;
import com.patrickissl.springjwt.payload.request.AdvertenciaRequest;
import com.patrickissl.springjwt.payload.response.AdvertenciaResponse;
import com.patrickissl.springjwt.payload.response.MessageResponse;
import com.patrickissl.springjwt.repository.AdvertenciaRepository;
import com.patrickissl.springjwt.repository.UserRepository;
import com.patrickissl.springjwt.config.exceptions.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/advertencias")
public class AdvertenciaController {

    @Autowired
    private AdvertenciaRepository advertenciaRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> getAllAdvertencias(@RequestParam Long userId) {
        try {
            if (!userRepository.existsById(userId)) {
                throw new ResourceNotFoundException("Usuário não encontrado");
            }

            List<Advertencia> advertencias = advertenciaRepository.findByUserIdOrderByDataAdvertenciaDesc(userId);
            List<AdvertenciaResponse> response = advertencias.stream()
                    .map(AdvertenciaResponse::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao buscar advertências: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> getAdvertencia(@PathVariable Long id) {
        try {
            Advertencia advertencia = advertenciaRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Advertência não encontrada"));
            return ResponseEntity.ok(AdvertenciaResponse.fromEntity(advertencia));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao buscar advertência: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('MODERATOR') or hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> createAdvertencia(@Valid @RequestBody AdvertenciaRequest advertenciaRequest) {
        try {
            User user = userRepository.findById(advertenciaRequest.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

            // Obtém o usuário autenticado que está criando a advertência
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User criadoPor = userRepository.findByUsername(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Erro ao identificar o usuário autenticado"));

            Advertencia advertencia = new Advertencia();
            advertencia.setUser(user);
            advertencia.setMotivo(advertenciaRequest.getMotivo());
            advertencia.setDescricao(advertenciaRequest.getDescricao());
            advertencia.setCriadoPor(criadoPor);

            Advertencia savedAdvertencia = advertenciaRepository.save(advertencia);
            return ResponseEntity.ok(AdvertenciaResponse.fromEntity(savedAdvertencia));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao criar advertência: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> deleteAdvertencia(@PathVariable Long id) {
        try {
            if (!advertenciaRepository.existsById(id)) {
                throw new ResourceNotFoundException("Advertência não encontrada");
            }

            advertenciaRepository.deleteById(id);
            return ResponseEntity.ok(new MessageResponse("Advertência deletada com sucesso"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Erro ao deletar advertência: " + e.getMessage()));
        }
    }
} 