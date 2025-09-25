package com.patrickissl.springjwt.models.entitys;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "advertencias")
public class Advertencia {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String motivo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private LocalDateTime dataAdvertencia;

    @ManyToOne
    @JoinColumn(name = "criado_por_id", nullable = false)
    private User criadoPor;

    @PrePersist
    protected void onCreate() {
        dataAdvertencia = LocalDateTime.now();
    }
} 