package com.patrickissl.springjwt.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdvertenciaRequest {
    @NotNull(message = "O ID do usuário é obrigatório")
    private Long userId;

    @NotBlank(message = "O motivo é obrigatório")
    private String motivo;

    @NotBlank(message = "A descrição é obrigatória")
    private String descricao;
} 