package com.patrickissl.springjwt.enums;

public enum TipoDocumento {
    NR("Norma Regulamentadora"),
    ASO("Atestado de Saúde Ocupacional"),
    FICHA_EPI("Ficha de EPI"),
    DESCONHECIDO("Documento Desconhecido");

    private final String descricao;

    TipoDocumento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
} 