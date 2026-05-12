package com.studentoverflow.mapper;

import com.studentoverflow.dto.response.StudySessionResponse;
import com.studentoverflow.entity.StudySession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// Converte StudySession entity → StudySessionResponse DTO (mapping base senza dati
// calcolati runtime come goingCount e myRsvp, che rimangono nel service)
@Mapper(componentModel = "spring")
public interface StudySessionMapper {

    @Mapping(source = "group.uuid",         target = "groupUuid")
    @Mapping(source = "group.name",         target = "groupName")
    @Mapping(source = "creator.uuid",       target = "creatorUuid")
    @Mapping(source = "creator.fullName",   target = "creatorFullName")
    @Mapping(target = "status",  expression = "java(session.getStatus().name())")
    // goingCount e myRsvp non possono venire dall'entity: il service li calcola
    // e li passa al builder direttamente
    @Mapping(target = "goingCount", ignore = true)
    @Mapping(target = "myRsvp",     ignore = true)
    StudySessionResponse toResponse(StudySession session);
}
