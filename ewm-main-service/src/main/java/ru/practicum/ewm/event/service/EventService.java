package ru.practicum.ewm.event.service;

import java.util.List;

import ru.practicum.ewm.event.dto.*;

public interface EventService {
    List<EventPublicDto> findEvents(EventSearchParamsDto params);
}