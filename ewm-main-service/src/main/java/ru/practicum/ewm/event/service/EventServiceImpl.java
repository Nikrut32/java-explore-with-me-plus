package ru.practicum.ewm.event.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.dto.EventPublicDto;
import ru.practicum.ewm.event.dto.EventSearchParamsDto;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.event.repository.EventSpecification;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.model.Event;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService{

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Override
    public List<EventPublicDto> findEvents(EventSearchParamsDto params) {
        int from = (params.getFrom() == null || params.getFrom() < 0) ? 0 : params.getFrom();
        int size = (params.getSize() == null || params.getSize() <= 0) ? 10 : params.getSize();

        Sort sorting = Sort.unsorted();
        if ("EVENT_DATE".equalsIgnoreCase(params.getSort())) {
            sorting = Sort.by(Sort.Direction.ASC, "eventDate");
        } else if ("VIEWS".equalsIgnoreCase(params.getSort())) {
            sorting = Sort.by(Sort.Direction.DESC, "views");
        }

        int pageNumber = from / size;
        Pageable pageable = PageRequest.of(pageNumber, size, sorting);

        LocalDateTime rangeStart = params.getRangeStart();
        if (rangeStart == null) {
            rangeStart = LocalDateTime.now();
        }
        LocalDateTime rangeEnd = params.getRangeEnd();

        Specification<Event> spec = EventSpecification.getSpecification(
                params.getText(),
                params.getCategories(),
                params.getPaid(),
                rangeStart,
                rangeEnd,
                params.getOnlyAvailable()
        );

        return eventRepository.findAll(spec, pageable).getContent().stream()
                .map(eventMapper::toPublicDto)
                .toList();
    }

    @GetMapping("/{id}")
    public EventPublicDto findEventById (Long id) {
        return eventMapper.toPublicDto(eventRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Event with id=" + id + " was not found")));
    }
}