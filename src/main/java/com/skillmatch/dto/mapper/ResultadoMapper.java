package com.skillmatch.dto.mapper;

import com.skillmatch.dto.response.ResultadoResponse;
import com.skillmatch.model.entity.Resultado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ResultadoMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "evaluacion.id", target = "evaluacionId")
    @Mapping(source = "evaluacion.titulo", target = "evaluacionTitulo")
    ResultadoResponse toDto(Resultado resultado);
}
