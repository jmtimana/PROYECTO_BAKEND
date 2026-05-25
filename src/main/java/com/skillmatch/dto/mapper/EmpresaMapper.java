package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.EmpresaUpdateRequest;
import com.skillmatch.dto.response.EmpresaResponse;
import com.skillmatch.model.entity.EmpresaPerfil;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EmpresaMapper {

    @Mapping(source = "user.id", target = "userId")
    EmpresaResponse toDto(EmpresaPerfil empresa);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEmpresaFromDto(EmpresaUpdateRequest dto, @MappingTarget EmpresaPerfil empresa);
}
