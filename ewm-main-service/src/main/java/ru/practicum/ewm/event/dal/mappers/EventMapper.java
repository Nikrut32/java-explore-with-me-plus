package ru.practicum.ewm.event.dal.mappers;

import org.springframework.stereotype.Component;
import ru.practicum.ewm.categories.dto.CategoryDto;
import ru.practicum.ewm.event.dto.EventPublicDto;
import ru.practicum.ewm.model.Event;
import ru.practicum.ewm.dto.UserDto;

@Component
public class EventMapper {

    public EventPublicDto toPublicDto(Event event) {
        return EventPublicDto.builder()
                .id(event.getId())
                .annotation(event.getAnnotation())
                .category(CategoryDto.builder().id(event.getCategory().getId()).name(event.getCategory().getName()).build())
                .confirmedRequests(event.getConfirmedRequests())
                .eventDate(event.getEventDate())
                .initiator(UserDto.builder().id(event.getInitiator().getId()).name(event.getInitiator().getName()).build())
                .paid(event.getPaid())
                .title(event.getTitle())
                .views(event.getViews()).build();
    }
}