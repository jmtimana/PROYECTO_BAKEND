package com.skillmatch.dto.mapper;

import com.skillmatch.dto.request.UserUpdateRequest;
import com.skillmatch.dto.response.EmpresaResponse;
import com.skillmatch.dto.response.HabilidadResponse;
import com.skillmatch.dto.response.UserDetailResponse;
import com.skillmatch.dto.response.UserResponse;
import com.skillmatch.model.entity.User;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {HabilidadMapper.class, EmpresaMapper.class})
public interface UserMapper {

    @Mapping(target = "habilidades", source = "habilidades")
    @Mapping(target = "empresaPerfil", source = "empresaPerfil")
    UserDetailResponse toDetailDto(User user);

    UserResponse toDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromDto(UserUpdateRequest dto, @MappingTarget User user);
}
