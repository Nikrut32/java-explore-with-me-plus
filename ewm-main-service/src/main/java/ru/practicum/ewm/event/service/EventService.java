package ru.practicum.ewm.event.service;

import java.util.List;
import java.util.Map;


import ru.practicum.ewm.event.dto.*;

public interface EventService {

    List<EventShortDto> getUserEvents(Long userId, int from, int size);

    EventFullDto addEvent(Long userId, NewEventDto newEventDto);

    EventFullDto getUserEvent(Long userId, Long eventId);

    EventFullDto updateUserEvent(Long userId, Long eventId, UpdateEventUserRequest updateRequest);

    List<EventFullDto> searchAdmin(List<Long> users, List<String> states, List<Long> categories,
                                   String rangeStart, String rangeEnd, int from, int size);

    EventFullDto updateAdmin(Long eventId, UpdateEventAdminRequest dto);

    List<EventPublicDto> findEvents(EventSearchParamsDto params);

    EventPublicDto findEventById(Long id);

    Map<Long, Long> getConfirmedCounts(List<Long> eventIds);

    Map<Long, Long> getViewsCounts(List<Long> eventIds);
}