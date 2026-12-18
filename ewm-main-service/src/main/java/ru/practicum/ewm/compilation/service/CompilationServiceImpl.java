package ru.practicum.ewm.compilation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.compilation.dal.mappers.CompilationMapper;
import ru.practicum.ewm.compilation.dto.CompilationDto;
import ru.practicum.ewm.compilation.dto.NewCompilationDto;
import ru.practicum.ewm.compilation.dto.UpdateCompilationRequest;
import ru.practicum.ewm.compilation.model.Compilation;
import ru.practicum.ewm.compilation.repository.CompilationRepository;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.event.service.EventService;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.rating.RatingService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompilationServiceImpl implements CompilationService {

    private final CompilationRepository compilationRepository;
    private final EventRepository eventRepository;
    private final CompilationMapper compilationMapper;
    private final EventService eventService;
    private final RatingService ratingService;

    @Override
    @Transactional
    public CompilationDto create(NewCompilationDto dto) {
        if (compilationRepository.existsByTitle(dto.getTitle())) {
            throw new ConflictException("Compilation with title " + dto.getTitle() + " already exists");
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

        return compilationMapper.toDto(compilationRepository.save(compilation), getConfirmedMap(compilation),
                getViewsMap(compilation), getRatingMap(compilation));
    }

    @Override
    @Transactional
    public CompilationDto update(Long compId, UpdateCompilationRequest dto) {
        Compilation compilation = compilationRepository.findById(compId)
                .orElseThrow(() -> new NotFoundException("Compilation with id=" + compId + " was not found"));

        if (dto.getTitle() != null) {
            if (!compilation.getTitle().equals(dto.getTitle()) && compilationRepository.existsByTitle(dto.getTitle())) {
                throw new ConflictException("Compilation with title " + dto.getTitle() + " already exists");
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

        return compilationMapper.toDto(compilationRepository.save(compilation), getConfirmedMap(compilation),
                getViewsMap(compilation), getRatingMap(compilation));
    }

    public CompilationDto getCompilationById(long id) {
        Compilation compilation = compilationRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Compilation with id=" + id + " was not found"));

        return compilationMapper.toDto(compilation, getConfirmedMap(compilation),
                getViewsMap(compilation), getRatingMap(compilation));
    }

    public List<CompilationDto> getCompilations(Boolean pinned, int offset, int limit) {
        return compilationRepository.findByPinnedOrderByIdAsc(pinned, PageRequest.of(offset / limit, limit))
                .stream()
                .map(compilation -> compilationMapper.toDto(compilationRepository.save(compilation),
                        getConfirmedMap(compilation), getViewsMap(compilation), getRatingMap(compilation)))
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

    private Map<Long, Long> getConfirmedMap(Compilation compilation) {
        List<Long> eventIds = compilation.getEvents().stream()
                .map(event -> event.getId())
                .toList();

        return eventService.getConfirmedCounts(eventIds);
    }

    private Map<Long, Long> getViewsMap(Compilation compilation) {
        List<Long> eventIds = compilation.getEvents().stream()
                .map(event -> event.getId())
                .toList();

        return eventService.getViewsCounts(eventIds);
    }

    private Map<Long, Long> getRatingMap(Compilation compilation) {
        List<Long> eventIds = compilation.getEvents().stream()
                .map(event -> event.getId())
                .toList();

        return ratingService.getEventsRating(eventIds);
    }
}