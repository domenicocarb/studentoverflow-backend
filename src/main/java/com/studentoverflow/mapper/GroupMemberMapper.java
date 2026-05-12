package com.studentoverflow.mapper;

import com.studentoverflow.dto.response.GroupMemberResponse;
import com.studentoverflow.entity.GroupMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// Converte GroupMember entity → GroupMemberResponse DTO
// I campi user.uuid, user.fullName ecc. vengono navigati da MapStruct tramite il "." nella source
@Mapper(componentModel = "spring")
public interface GroupMemberMapper {

    @Mapping(source = "user.uuid",     target = "userUuid")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.avatarUrl",target = "avatarUrl")
    @Mapping(target = "role", expression = "java(member.getRole().name())")
    GroupMemberResponse toResponse(GroupMember member);
}
