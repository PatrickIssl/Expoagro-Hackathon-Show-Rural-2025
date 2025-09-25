package com.patrickissl.springjwt.repository;

import com.patrickissl.springjwt.models.entitys.Advertencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdvertenciaRepository extends JpaRepository<Advertencia, Long> {
    List<Advertencia> findByUserId(Long userId);
    List<Advertencia> findByUserIdOrderByDataAdvertenciaDesc(Long userId);
} 