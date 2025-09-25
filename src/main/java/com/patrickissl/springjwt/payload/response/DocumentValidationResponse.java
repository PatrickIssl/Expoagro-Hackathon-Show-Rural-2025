package com.patrickissl.springjwt.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class DocumentValidationResponse {
    private String nomeCurso;
    
    @JsonProperty("isValid")
    private boolean valid;
    
    private List<String> datasInformadas;
    private String mensagem;

    public DocumentValidationResponse() {
    }

    public DocumentValidationResponse(String nomeCurso, boolean valid, List<String> datasInformadas, String mensagem) {
        this.nomeCurso = nomeCurso;
        this.valid = valid;
        this.datasInformadas = datasInformadas;
        this.mensagem = mensagem;
    }

    // Getters e Setters
    public String getNomeCurso() {
        return nomeCurso;
    }

    public void setNomeCurso(String nomeCurso) {
        this.nomeCurso = nomeCurso;
    }

    @JsonProperty("isValid")
    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public List<String> getDatasInformadas() {
        return datasInformadas;
    }

    public void setDatasInformadas(List<String> datasInformadas) {
        this.datasInformadas = datasInformadas;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
} 