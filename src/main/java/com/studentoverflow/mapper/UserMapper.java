package com.studentoverflow.mapper;

import com.studentoverflow.dto.response.UserResponse;
import com.studentoverflow.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// @Mapper(componentModel = "spring"): MapStruct genera un'implementazione
// che Spring registra come bean (@Component) → iniettabile con @Autowired
@Mapper(componentModel = "spring")
public interface UserMapper {

    // MapStruct usa i nomi dei campi per abbinare automaticamente Entity → DTO.
    // Quando il nome del campo nel DTO differisce dall'entity, si usa @Mapping.
    // role e provider sono enum; MapStruct chiama .name() automaticamente.
    @Mapping(target = "role",     expression = "java(user.getRole().name())")
    @Mapping(target = "provider", expression = "java(user.getProvider().name())")
    UserResponse toResponse(User user);
}
