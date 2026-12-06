package ru.practicum.ewm.event.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.practicum.ewm.categories.dto.CategoryDto;
import ru.practicum.ewm.dto.LocationDto;
import ru.practicum.ewm.dto.UserDto;
import ru.practicum.ewm.event.model.EventState;
import ru.practicum.ewm.model.Location;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventPublicDto {

    private Long id;
    private String annotation;
    private CategoryDto category;
    private Long confirmedRequests;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime eventDate;

    private UserDto initiator;
    private Boolean paid;
    private String title;
    private Long views;
    private String description;
    private Integer participantLimit;
    private EventState state;
    private LocalDateTime createdOn;
    private LocalDateTime publishedOn;
    private LocationDto location;
    private Boolean requestModeration;
}