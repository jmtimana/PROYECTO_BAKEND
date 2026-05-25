package com.skillmatch.model.entity;

import com.skillmatch.model.enums.TipoPregunta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluacion_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Evaluacion evaluacion;

    @Column(nullable = false)
    private String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pregunta", nullable = false)
    private TipoPregunta tipoPregunta;

    private String lenguaje;

    @Column(name = "codigo_plantilla")
    private String codigoPlantilla;

    @Column(name = "solucion_esperada")
    private String solucionEsperada;

    @Column(name = "casos_de_prueba")
    private String casosDePrueba;

    @Column(nullable = false)
    private Integer puntaje;

    private Integer orden;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
