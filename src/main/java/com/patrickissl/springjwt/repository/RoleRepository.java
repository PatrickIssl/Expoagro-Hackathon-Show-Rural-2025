package com.patrickissl.springjwt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.patrickissl.springjwt.models.entitys.Role;
import com.patrickissl.springjwt.models.enums.ERole;

import lombok.Data;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByName(ERole name);
  boolean existsByName(ERole name);
}
