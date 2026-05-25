package com.skillmatch.dto.mapper;

import com.skillmatch.dto.response.PostulacionResponse;
import com.skillmatch.model.entity.Postulacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PostulacionMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.nombre", target = "userName")
    @Mapping(source = "ofertaLaboral.id", target = "ofertaLaboralId")
    @Mapping(source = "ofertaLaboral.titulo", target = "ofertaTitulo")
    @Mapping(source = "user.skillMatchScore", target = "userSkillMatchScore")
    PostulacionResponse toDto(Postulacion postulacion);
}
