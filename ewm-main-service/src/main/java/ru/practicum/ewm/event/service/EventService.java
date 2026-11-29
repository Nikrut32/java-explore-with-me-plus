package ru.practicum.ewm.event.service;

import ru.practicum.ewm.event.dto.EventFullDto;
import ru.practicum.ewm.event.dto.UpdateEventAdminRequest;

import java.util.List;

public interface EventService {
    List<EventFullDto> searchAdmin(List<Long> users, List<String> states, List<Long> categories,
                                   String rangeStart, String rangeEnd, int from, int size);

    EventFullDto updateAdmin(Long eventId, UpdateEventAdminRequest dto);
}