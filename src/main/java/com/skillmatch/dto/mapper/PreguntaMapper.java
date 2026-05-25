package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.PreguntaCreateRequest;
import com.skillmatch.dto.request.PreguntaUpdateRequest;
import com.skillmatch.dto.response.PreguntaResponse;
import com.skillmatch.model.entity.Pregunta;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PreguntaMapper {

    @Mapping(source = "evaluacion.id", target = "evaluacionId")
    PreguntaResponse toDto(Pregunta pregunta);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluacion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Pregunta toEntity(PreguntaCreateRequest dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluacion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updatePreguntaFromDto(PreguntaUpdateRequest dto, @MappingTarget Pregunta pregunta);
}
