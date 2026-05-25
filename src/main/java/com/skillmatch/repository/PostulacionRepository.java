package com.skillmatch.repository;

import com.skillmatch.model.entity.Postulacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {
    Page<Postulacion> findByUserId(Long userId, Pageable pageable);
    Page<Postulacion> findByOfertaLaboralId(Long ofertaLaboralId, Pageable pageable);
    Optional<Postulacion> findByUserIdAndOfertaLaboralId(Long userId, Long ofertaLaboralId);
    boolean existsByUserIdAndOfertaLaboralId(Long userId, Long ofertaLaboralId);

    boolean existsByOfertaLaboralId(Long ofertaLaboralId);
}
