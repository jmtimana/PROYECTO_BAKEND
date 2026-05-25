package com.skillmatch.dto.mapper;

import com.skillmatch.dto.response.RespuestaResponse;
import com.skillmatch.model.entity.Respuesta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RespuestaMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "pregunta.id", target = "preguntaId")
    @Mapping(source = "evaluacion.id", target = "evaluacionId")
    RespuestaResponse toDto(Respuesta respuesta);
}
