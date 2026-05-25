package com.skillmatch.repository;

import com.skillmatch.model.entity.EmpresaPerfil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmpresaPerfilRepository extends JpaRepository<EmpresaPerfil, Long> {
    Optional<EmpresaPerfil> findByUserId(Long userId);
    boolean existsByRuc(String ruc);
}
