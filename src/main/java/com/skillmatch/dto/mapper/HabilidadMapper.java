package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.HabilidadCreateRequest;
import com.skillmatch.dto.response.HabilidadResponse;
import com.skillmatch.model.entity.Habilidad;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HabilidadMapper {

    HabilidadResponse toDto(Habilidad habilidad);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuarios", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    @Mapping(target = "ofertasLaborales", ignore = true)
    Habilidad toEntity(HabilidadCreateRequest dto);
}
