package ru.practicum.ewm.compilation.dal.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.compilation.dto.CompilationDto;
import ru.practicum.ewm.compilation.model.Compilation;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.dto.EventPublicDto;
import ru.practicum.ewm.event.service.EventService; // <-- Внедряем EventService

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CompilationMapper {
    private final EventMapper eventMapper;
    private final EventService eventService; // <-- Используем хелперы из EventService

    public CompilationDto toDto(Compilation compilation) {
        List<Long> eventIds = compilation.getEvents().stream()
                .map(event -> event.getId())
                .toList();

        Map<Long, Long> confirmedMap = eventService.getConfirmedCounts(eventIds);
        Map<Long, Long> viewsMap = eventService.getViewsCounts(eventIds);

        List<EventPublicDto> eventsDto = compilation.getEvents().stream()
                .map(event -> eventMapper.toPublicDto(
                        event,
                        confirmedMap.getOrDefault(event.getId(), 0L),
                        viewsMap.getOrDefault(event.getId(), 0L)
                ))
                .toList();

        return CompilationDto.builder()
                .id(compilation.getId())
                .pinned(compilation.getPinned())
                .title(compilation.getTitle())
                .events(eventsDto)
                .build();
    }
}