package com.studentoverflow.mapper;

import com.studentoverflow.dto.response.NotificationResponse;
import com.studentoverflow.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// Converte Notification entity → NotificationResponse DTO
@Mapper(componentModel = "spring")
public interface NotificationMapper {

    // type è un enum: MapStruct chiama automaticamente .name() sul valore
    @Mapping(target = "type", expression = "java(notification.getType().name())")
    NotificationResponse toResponse(Notification notification);
}
