package com.patrickissl.springjwt.payload.response;

import com.patrickissl.springjwt.enums.TipoDocumento;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DocumentoAnaliseResponse {
    private TipoDocumento tipoDocumento;
    private String numero;
    private boolean isValid;
    private List<String> datasEncontradas;
    private String nomeColaborador;
    private String empresa;
    private String detalhesAdicionais;
    private String textoExtraido;

    public DocumentoAnaliseResponse() {
    }

} 