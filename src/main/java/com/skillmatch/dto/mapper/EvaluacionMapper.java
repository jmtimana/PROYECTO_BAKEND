package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.EvaluacionCreateRequest;
import com.skillmatch.dto.request.EvaluacionUpdateRequest;
import com.skillmatch.dto.response.EvaluacionDetailResponse;
import com.skillmatch.dto.response.EvaluacionResponse;
import com.skillmatch.model.entity.Evaluacion;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {HabilidadMapper.class, PreguntaMapper.class})
public interface EvaluacionMapper {

    @Mapping(source = "createdBy.id", target = "createdBy")
    EvaluacionResponse toDto(Evaluacion evaluacion);

    @Mapping(source = "createdBy.id", target = "createdBy")
    EvaluacionDetailResponse toDetailDto(Evaluacion evaluacion);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "preguntas", ignore = true)
    @Mapping(target = "resultados", ignore = true)
    @Mapping(target = "respuestas", ignore = true)
    @Mapping(target = "habilidades", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Evaluacion toEntity(EvaluacionCreateRequest dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "preguntas", ignore = true)
    @Mapping(target = "resultados", ignore = true)
    @Mapping(target = "respuestas", ignore = true)
    @Mapping(target = "habilidades", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEvaluacionFromDto(EvaluacionUpdateRequest dto, @MappingTarget Evaluacion evaluacion);
}
