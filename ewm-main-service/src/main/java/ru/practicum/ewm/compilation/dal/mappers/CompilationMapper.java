package ru.practicum.ewm.compilation.dal.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.compilation.dto.CompilationDto;
import ru.practicum.ewm.compilation.model.Compilation;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.dto.EventPublicDto;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CompilationMapper {
    private final EventMapper eventMapper;

    public CompilationDto toDto(Compilation compilation, Map<Long, Long> confirmedMap,
                                Map<Long, Long> viewsMap, Map<Long, Long> ratingMap) {
        List<EventPublicDto> eventsDto = compilation.getEvents().stream()
                .map(event -> eventMapper.toPublicDto(
                        event,
                        confirmedMap.getOrDefault(event.getId(), 0L),
                        viewsMap.getOrDefault(event.getId(), 0L),
                        ratingMap.getOrDefault(event.getId(), 0L)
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