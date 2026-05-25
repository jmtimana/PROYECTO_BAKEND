package com.skillmatch.model.entity;

import com.skillmatch.model.enums.EstadoOferta;
import com.skillmatch.model.enums.Modalidad;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ofertas_laborales")
public class OfertaLaboral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User empresaUser;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descripcion;

    private String ubicacion;

    @Enumerated(EnumType.STRING)
    private Modalidad modalidad;

    @Column(name = "salario_min")
    private Double salarioMin;

    @Column(name = "salario_max")
    private Double salarioMax;

    @Column(name = "score_minimo_requerido")
    private Double scoreMinimoRequerido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOferta estado;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "ofertaLaboral", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private List<Postulacion> postulaciones = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "oferta_habilidades",
            joinColumns = @JoinColumn(name = "oferta_laboral_id"),
            inverseJoinColumns = @JoinColumn(name = "habilidad_id"))
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Habilidad> habilidades = new HashSet<>();
}
