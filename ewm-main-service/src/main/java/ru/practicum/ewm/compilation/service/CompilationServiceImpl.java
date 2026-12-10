package ru.practicum.ewm.compilation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.compilation.dal.mappers.CompilationMapper;
import ru.practicum.ewm.compilation.dto.CompilationDto;
import ru.practicum.ewm.compilation.dto.NewCompilationDto;
import ru.practicum.ewm.compilation.dto.UpdateCompilationRequest;
import ru.practicum.ewm.compilation.model.Compilation;
import ru.practicum.ewm.compilation.repository.CompilationRepository;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.dto.EventPublicDto;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.event.model.Event;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompilationServiceImpl implements CompilationService {

    private final CompilationRepository compilationRepository;
    private final EventRepository eventRepository;
    private final CompilationMapper compilationMapper;
    private final EventMapper eventMapper;

    @Override
    @Transactional
    public CompilationDto create(NewCompilationDto dto) {
        if (compilationRepository.existsByTitle(dto.getTitle())) {
            throw new ConflictException(
                    "could not execute statement; SQL [n/a]; constraint [uq_compilation_name]; " +
                            "nested exception is org.hibernate.exception.ConstraintViolationException: could not execute statement");
        }

        Set<Event> events = new HashSet<>();
        if (dto.getEvents() != null && !dto.getEvents().isEmpty()) {
            events.addAll(eventRepository.findAllById(dto.getEvents()));
        }

        Compilation compilation = Compilation.builder()
                .title(dto.getTitle())
                .pinned(dto.getPinned() != null && dto.getPinned())
                .events(events)
                .build();

        return toDto(compilationRepository.save(compilation));
    }

    @Override
    @Transactional
    public CompilationDto update(Long compId, UpdateCompilationRequest dto) {
        Compilation compilation = compilationRepository.findById(compId)
                .orElseThrow(() -> new NotFoundException("Compilation with id=" + compId + " was not found"));

        if (dto.getTitle() != null) {
            if (!compilation.getTitle().equals(dto.getTitle()) && compilationRepository.existsByTitle(dto.getTitle())) {
                throw new ConflictException(
                        "could not execute statement; SQL [n/a]; constraint [uq_compilation_name]; " +
                                "nested exception is org.hibernate.exception.ConstraintViolationException: could not execute statement");
            }
            compilation.setTitle(dto.getTitle());
        }

        if (dto.getPinned() != null) {
            compilation.setPinned(dto.getPinned());
        }

        if (dto.getEvents() != null) {
            Set<Event> newEvents = new HashSet<>(eventRepository.findAllById(dto.getEvents()));
            compilation.setEvents(newEvents);
        }

        return toDto(compilationRepository.save(compilation));

    }

    public CompilationDto getCompilationById(long id) {
        return compilationMapper.toDto(compilationRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Compilation with id=" + id + " was not found")));
    }

    public List<CompilationDto> getCompilations(Boolean pinned, int from, int size) {
        return compilationRepository.findByPinnedAndIdGreaterThanOrderByIdAsc(pinned, from, Limit.of(size)).stream()
                .map(compilationMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long compId) {
        if (!compilationRepository.existsById(compId)) {
            throw new NotFoundException("Compilation with id=" + compId + " was not found");
        }
        compilationRepository.deleteById(compId);
    }

    private CompilationDto toDto(Compilation compilation) {
        List<EventPublicDto> eventDtos = compilation.getEvents().stream()
                .map(event -> eventMapper.toPublicDto(event, 0L, 0L))
                .toList();

        return CompilationDto.builder()
                .id(compilation.getId())
                .pinned(compilation.getPinned())
                .title(compilation.getTitle())
                .events(eventDtos)
                .build();
    }
}