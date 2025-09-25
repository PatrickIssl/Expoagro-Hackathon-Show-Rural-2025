package com.patrickissl.springjwt.payload.response;

import com.patrickissl.springjwt.models.entitys.Advertencia;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdvertenciaResponse {
    private Long id;
    private Long userId;
    private String username;
    private String motivo;
    private String descricao;
    private LocalDateTime dataAdvertencia;
    private Long criadoPorId;
    private String criadoPorUsername;

    public static AdvertenciaResponse fromEntity(Advertencia advertencia) {
        AdvertenciaResponse response = new AdvertenciaResponse();
        response.setId(advertencia.getId());
        response.setUserId(advertencia.getUser().getId());
        response.setUsername(advertencia.getUser().getUsername());
        response.setMotivo(advertencia.getMotivo());
        response.setDescricao(advertencia.getDescricao());
        response.setDataAdvertencia(advertencia.getDataAdvertencia());
        response.setCriadoPorId(advertencia.getCriadoPor().getId());
        response.setCriadoPorUsername(advertencia.getCriadoPor().getUsername());
        return response;
    }
} 