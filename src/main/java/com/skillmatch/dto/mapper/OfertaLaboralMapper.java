package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.OfertaLaboralCreateRequest;
import com.skillmatch.dto.request.OfertaLaboralUpdateRequest;
import com.skillmatch.dto.response.OfertaLaboralDetailResponse;
import com.skillmatch.dto.response.OfertaLaboralResponse;
import com.skillmatch.model.entity.OfertaLaboral;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {HabilidadMapper.class})
public interface OfertaLaboralMapper {

    @Mapping(source = "empresaUser.id", target = "empresaUserId")
    @Mapping(source = "empresaUser.nombre", target = "empresaNombre")
    @Mapping(target = "postulacionesCount", expression = "java(oferta.getPostulaciones() != null ? oferta.getPostulaciones().size() : 0)")
    OfertaLaboralResponse toDto(OfertaLaboral oferta);

    @Mapping(source = "empresaUser.id", target = "empresaUserId")
    @Mapping(source = "empresaUser.nombre", target = "empresaNombre")
    @Mapping(source = "empresaUser.empresaPerfil.razonSocial", target = "empresaRazonSocial")
    @Mapping(target = "postulacionesCount", expression = "java(oferta.getPostulaciones() != null ? oferta.getPostulaciones().size() : 0)")
    OfertaLaboralDetailResponse toDetailDto(OfertaLaboral oferta);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "empresaUser", ignore = true)
    @Mapping(target = "postulaciones", ignore = true)
    @Mapping(target = "habilidades", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    OfertaLaboral toEntity(OfertaLaboralCreateRequest dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "empresaUser", ignore = true)
    @Mapping(target = "postulaciones", ignore = true)
    @Mapping(target = "habilidades", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateOfertaFromDto(OfertaLaboralUpdateRequest dto, @MappingTarget OfertaLaboral oferta);
}
