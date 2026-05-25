package com.skillmatch.repository;

import com.skillmatch.model.entity.Postulacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {
    List<Postulacion> findByUserId(Long userId);
    List<Postulacion> findByOfertaLaboralId(Long ofertaLaboralId);
    Optional<Postulacion> findByUserIdAndOfertaLaboralId(Long userId, Long ofertaLaboralId);
    boolean existsByUserIdAndOfertaLaboralId(Long userId, Long ofertaLaboralId);

    @Query("SELECT COUNT(p) FROM Postulacion p WHERE p.ofertaLaboral.id = :ofertaId")
    int countByOfertaLaboralId(Long ofertaId);
}
