package ru.practicum.ewm.event.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.StatsClient;
import ru.practicum.ewm.ViewStats;
import ru.practicum.ewm.category.model.Category;
import ru.practicum.ewm.category.repository.CategoryRepository;
import ru.practicum.ewm.category.dto.CategoryDto;
import ru.practicum.ewm.event.dto.LocationDto;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.event.model.EventState;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.dto.*;
import ru.practicum.ewm.event.model.UserStateAction;
import ru.practicum.ewm.event.repository.EventSpecification;
import ru.practicum.ewm.exception.BadRequestException;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.model.*;
import ru.practicum.ewm.rating.RatingService;
import ru.practicum.ewm.request.RequestRepository;
import ru.practicum.ewm.user.UserRepository;
import ru.practicum.ewm.user.dto.UserShortDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long MIN_HOURS_BEFORE_EVENT = 2L;

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final RequestRepository requestRepository;
    private final RatingService ratingService;
    private final EventMapper eventMapper;
    private final StatsClient statsClient;
    private final ObjectMapper objectMapper;

    @Override
    public List<EventShortDto> getUserEvents(Long userId, int from, int size) {
        findUserOrThrow(userId);
        PageRequest pageRequest = PageRequest.of(from / size, size, Sort.by("id").ascending());
        List<Event> events = eventRepository.findAllByInitiatorId(userId, pageRequest).getContent();
        if (events.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> eventIds = events.stream().map(Event::getId).collect(Collectors.toList());
        Map<Long, Long> confirmedMap = getConfirmedCounts(eventIds);
        Map<Long, Long> viewsMap = getViewsCounts(eventIds);
        Map<Long, Long> ratingMap = ratingService.getEventsRating(eventIds);

        return events.stream().map(event -> eventMapper.toShortDto(event,
                confirmedMap.getOrDefault(event.getId(), 0L),
                viewsMap.getOrDefault(event.getId(), 0L),
                ratingMap.getOrDefault(event.getId(), 0L))).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventFullDto addEvent(Long userId, NewEventDto newEventDto) {
        User initiator = findUserOrThrow(userId);
        Category category = findCategoryOrThrow(newEventDto.getCategory());

        LocalDateTime now = LocalDateTime.now();
        validateEventDate(newEventDto.getEventDate(), now);

        Event event = eventMapper.toEntity(newEventDto, category, initiator, now);
        Event saved = eventRepository.save(event);
        log.info("Создано событие id={} пользователем userId={}", saved.getId(), userId);

        return eventMapper.toFullDto(saved, 0L, 0L, 0L);
    }

    @Override
    public EventFullDto getUserEvent(Long userId, Long eventId) {
        findUserOrThrow(userId);
        Event event = findUserEventOrThrow(userId, eventId);

        long confirmed = requestRepository.countByEventIdAndStatus(eventId, RequestStatus.CONFIRMED);
        long views = getViewsCounts(List.of(eventId)).getOrDefault(eventId, 0L);
        long rating = ratingService.getEventRating(eventId);

        return eventMapper.toFullDto(event, confirmed, views, rating);
    }

    @Override
    @Transactional
    public EventFullDto updateUserEvent(Long userId, Long eventId, UpdateEventUserRequest updateRequest) {
        findUserOrThrow(userId);
        Event event = findUserEventOrThrow(userId, eventId);

        if (event.getState() == EventState.PUBLISHED) {
            throw new ConflictException("Изменять можно только отмененные события или события" +
                    " в состоянии ожидания модерации");
        }

        LocalDateTime now = LocalDateTime.now();
        if (updateRequest.getEventDate() != null) {
            validateEventDate(updateRequest.getEventDate(), now);
            event.setEventDate(updateRequest.getEventDate());
        }

        if (updateRequest.getAnnotation() != null) {
            event.setAnnotation(updateRequest.getAnnotation());
        }
        if (updateRequest.getCategory() != null) {
            event.setCategory(findCategoryOrThrow(updateRequest.getCategory()));
        }
        if (updateRequest.getDescription() != null) {
            event.setDescription(updateRequest.getDescription());
        }
        if (updateRequest.getLocation() != null) {
            event.getLocation().setLat(updateRequest.getLocation().getLat());
            event.getLocation().setLon(updateRequest.getLocation().getLon());
        }
        if (updateRequest.getPaid() != null) {
            event.setPaid(updateRequest.getPaid());
        }
        if (updateRequest.getParticipantLimit() != null) {
            event.setParticipantLimit(updateRequest.getParticipantLimit());
        }
        if (updateRequest.getRequestModeration() != null) {
            event.setRequestModeration(updateRequest.getRequestModeration());
        }
        if (updateRequest.getTitle() != null) {
            event.setTitle(updateRequest.getTitle());
        }

        if (updateRequest.getStateAction() != null) {
            if (updateRequest.getStateAction() == UserStateAction.SEND_TO_REVIEW) {
                event.setState(EventState.PENDING);
            } else if (updateRequest.getStateAction() == UserStateAction.CANCEL_REVIEW) {
                event.setState(EventState.CANCELED);
            }
        }

        Event updated = eventRepository.save(event);
        long confirmed = requestRepository.countByEventIdAndStatus(eventId, RequestStatus.CONFIRMED);
        long views = getViewsCounts(List.of(eventId)).getOrDefault(eventId, 0L);
        long rating = ratingService.getEventRating(eventId);

        return eventMapper.toFullDto(updated, confirmed, views, rating);
    }

    @Override
    public List<EventPublicDto> findEvents(EventSearchParamsDto params) {
        int from = (params.getFrom() == null || params.getFrom() < 0) ? 0 : params.getFrom();
        int size = (params.getSize() == null || params.getSize() <= 0) ? 10 : params.getSize();

        LocalDateTime rangeStart = params.getRangeStart();
        if (rangeStart == null) {
            rangeStart = LocalDateTime.now();
        }
        LocalDateTime rangeEnd = params.getRangeEnd();

        if (params.getRangeStart() != null && params.getRangeEnd() != null &&
                params.getRangeStart().isAfter(params.getRangeEnd())) {
            throw new BadRequestException("Date parameter error");
        }

        Specification<Event> spec = EventSpecification.getSpecification(
                params.getText(),
                params.getCategories(),
                params.getPaid(),
                rangeStart,
                rangeEnd,
                params.getOnlyAvailable()
        );

        boolean sortByViews = "VIEWS".equalsIgnoreCase(params.getSort());
        boolean sortByRating = "RATING".equalsIgnoreCase(params.getSort());

        List<Event> events;
        if (sortByViews || sortByRating) {
            events = eventRepository.findAll(spec);
        } else {
            Sort sorting = Sort.unsorted();
            if ("EVENT_DATE".equalsIgnoreCase(params.getSort())) {
                sorting = Sort.by(Sort.Direction.ASC, "eventDate");
            }
            Pageable pageable = PageRequest.of(from / size, size, sorting);
            events = eventRepository.findAll(spec, pageable).getContent();
        }

        if (events.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> eventIds = events.stream().map(Event::getId).collect(Collectors.toList());
        Map<Long, Long> confirmedMap = getConfirmedCounts(eventIds);
        Map<Long, Long> viewsMap = getViewsCounts(eventIds);
        Map<Long, Long> ratingMap = ratingService.getEventsRating(eventIds);

        List<EventPublicDto> result = events.stream()
                .map(event -> eventMapper.toPublicDto(
                        event,
                        confirmedMap.getOrDefault(event.getId(), 0L),
                        viewsMap.getOrDefault(event.getId(), 0L),
                        ratingMap.getOrDefault(event.getId(), 0L)))
                .collect(Collectors.toList());

        if (sortByViews) {
            result.sort((a, b) -> Long.compare(b.getViews(), a.getViews()));
        } else if (sortByRating) {
            result.sort((a, b) -> Long.compare(b.getRating(), a.getRating()));
        }

        if (sortByRating || sortByViews) {
            int start = Math.min(from, result.size());
            int end = Math.min(start + size, result.size());
            return result.subList(start, end);
        }

        return result;
    }

    @Override
    public EventPublicDto findEventById(Long id) {
        Event event = eventRepository.findById(id).orElseThrow(()
                -> new NotFoundException("Event with id=" + id + " was not found"));

        if (event.getState() != EventState.PUBLISHED) {
            throw new NotFoundException("Event not published yet");
        }

        long confirmed = requestRepository.countByEventIdAndStatus(id, RequestStatus.CONFIRMED);
        long views = getViewsCounts(List.of(id)).getOrDefault(id, 0L);
        long rating = ratingService.getEventRating(id);

        return eventMapper.toPublicDto(event, confirmed, views, rating);
    }

    private void validateEventDate(LocalDateTime eventDate, LocalDateTime now) {
        if (eventDate.isBefore(now.plusHours(MIN_HOURS_BEFORE_EVENT))) {
            throw new BadRequestException("Дата и время начала события должны быть не " +
                    "раньше чем через 2 часа от текущего момента");
        }
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId).orElseThrow(() ->
                new NotFoundException("Пользователь с id=" + userId + " не найден"));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId).orElseThrow(() ->
                new NotFoundException("Категория с id=" + categoryId + " не найдена"));
    }

    private Event findUserEventOrThrow(Long userId, Long eventId) {
        return eventRepository.findByIdAndInitiatorId(eventId, userId).orElseThrow(() ->
                new NotFoundException("Событие с id=" + eventId + " у пользователя с id=" + userId + " не найдено"));
    }

    public Map<Long, Long> getConfirmedCounts(List<Long> eventIds) {
        if (eventIds.isEmpty()) return new HashMap<>();
        Map<Long, Long> result = new HashMap<>();
        for (RequestRepository.ConfirmedCountProjection row :
                requestRepository.countConfirmedByEventIds(eventIds, RequestStatus.CONFIRMED)) {
            result.put(row.getEventId(), row.getCnt());
        }
        return result;
    }

    public Map<Long, Long> getViewsCounts(List<Long> eventIds) {
        Map<Long, Long> viewsByEventId = new HashMap<>();
        if (eventIds.isEmpty()) {
            return viewsByEventId;
        }
        List<String> uris = eventIds.stream().map(id -> "/events/" + id).collect(Collectors.toList());
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime start = now.minusYears(50);
            LocalDateTime end = now.plusYears(50);
            ResponseEntity<Object> response = statsClient.getStats(start, end, uris, Boolean.TRUE);
            if (response != null && response.getBody() != null) {
                ViewStats[] stats = objectMapper.convertValue(response.getBody(), ViewStats[].class);
                for (ViewStats item : stats) {
                    if (item.getUri() != null && item.getUri().startsWith("/events/")) {
                        String idPart = item.getUri().substring("/events/".length());
                        try {
                            Long eventId = Long.parseLong(idPart);
                            viewsByEventId.put(eventId, item.getHits());
                        } catch (NumberFormatException ignored) {
                            log.debug("Не удалось распарсить id события из uri: {}", item.getUri());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Не удалось получить статистику просмотров из сервиса статистики: {}", e.getMessage());
        }
        return viewsByEventId;
    }

    @Override
    public List<EventFullDto> searchAdmin(List<Long> users, List<String> states, List<Long> categories,
                                          String rangeStart, String rangeEnd, int from, int size) {

        Specification<Event> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (users != null && !users.isEmpty()) {
                predicates.add(root.get("initiator").get("id").in(users));
            }
            if (states != null && !states.isEmpty()) {
                List<EventState> stateEnums = states.stream().map(EventState::valueOf).toList();
                predicates.add(root.get("state").in(stateEnums));
            }
            if (categories != null && !categories.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categories));
            }
            if (rangeStart != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), parseDateTime(rangeStart)));
            }
            if (rangeEnd != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("eventDate"), parseDateTime(rangeEnd)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(from / size, size, Sort.by("id").ascending());
        List<Event> events = eventRepository.findAll(spec, pageable).getContent();

        List<Long> eventIds = events.stream().map(Event::getId).toList();
        Map<Long, Long> confirmedMap = getConfirmedCounts(eventIds);
        Map<Long, Long> viewsMap = getViewsCounts(eventIds);
        Map<Long, Long> ratingMap = ratingService.getEventsRating(eventIds);

        return events.stream()
                .map(event -> toFullDtoAdmin(
                        event,
                        confirmedMap.getOrDefault(event.getId(), 0L),
                        viewsMap.getOrDefault(event.getId(), 0L),
                        ratingMap.getOrDefault(event.getId(), 0L)))
                .toList();
    }

    @Override
    @Transactional
    public EventFullDto updateAdmin(Long eventId, UpdateEventAdminRequest dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event with id=" + eventId + " was not found"));

        if (dto.getAnnotation() != null) {
            event.setAnnotation(dto.getAnnotation());
        }
        if (dto.getCategory() != null) {
            Category category = categoryRepository.findById(dto.getCategory())
                    .orElseThrow(() -> new NotFoundException("Category with id="
                            + dto.getCategory() + " was not found"));
            event.setCategory(category);
        }
        if (dto.getDescription() != null) {
            event.setDescription(dto.getDescription());
        }
        if (dto.getLocation() != null) {
            event.setLocation(eventMapper.toLocationEntity(dto.getLocation()));
        }
        if (dto.getPaid() != null) {
            event.setPaid(dto.getPaid());
        }
        if (dto.getParticipantLimit() != null) {
            event.setParticipantLimit(dto.getParticipantLimit());
        }
        if (dto.getRequestModeration() != null) {
            event.setRequestModeration(dto.getRequestModeration());
        }
        if (dto.getTitle() != null) {
            event.setTitle(dto.getTitle());
        }
        if (dto.getEventDate() != null) {
            if (dto.getEventDate().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Problem with the date event");
            }
            event.setEventDate(dto.getEventDate());
        }

        if (dto.getStateAction() != null) {
            switch (dto.getStateAction()) {
                case PUBLISH_EVENT -> {
                    if (event.getState() != EventState.PENDING) {
                        throw new ConflictException("Cannot publish the event because it's not in the right state: "
                                + event.getState());
                    }
                    if (event.getEventDate().isBefore(LocalDateTime.now().plusHours(1))) {
                        throw new ConflictException("Field: eventDate. Error: должно содержать дату, " +
                                "которая еще не наступила. Value: " + event.getEventDate().format(FORMATTER));
                    }
                    event.setState(EventState.PUBLISHED);
                    event.setPublishedOn(LocalDateTime.now());
                }
                case REJECT_EVENT -> {
                    if (event.getState() == EventState.PUBLISHED) {
                        throw new ConflictException("Cannot reject the event because it's not in the right state: "
                                + event.getState());
                    }
                    event.setState(EventState.CANCELED);
                }
            }
        }

        Event saved = eventRepository.save(event);
        long confirmed = requestRepository.countByEventIdAndStatus(
                saved.getId(), RequestStatus.CONFIRMED
        );
        long views = getViewsCounts(List.of(saved.getId())).getOrDefault(saved.getId(), 0L);
        long rating = ratingService.getEventRating(eventId);

        return toFullDtoAdmin(saved, confirmed, views, rating);
    }

    private EventFullDto toFullDtoAdmin(Event event, Long confirmed, Long views, Long rating) {
        return EventFullDto.builder()
                .id(event.getId())
                .annotation(event.getAnnotation())
                .category(CategoryDto.builder()
                        .id(event.getCategory().getId())
                        .name(event.getCategory().getName())
                        .build())
                .confirmedRequests(confirmed)
                .createdOn(event.getCreatedOn())
                .description(event.getDescription())
                .eventDate(event.getEventDate())
                .initiator(UserShortDto.builder()
                        .id(event.getInitiator().getId())
                        .name(event.getInitiator().getName())
                        .build())
                .location(LocationDto.builder()
                        .lat(event.getLocation().getLat())
                        .lon(event.getLocation().getLon())
                        .build())
                .paid(event.getPaid())
                .participantLimit(event.getParticipantLimit())
                .publishedOn(event.getPublishedOn())
                .requestModeration(event.getRequestModeration())
                .state(event.getState())
                .title(event.getTitle())
                .views(views)
                .rating(rating)
                .build();
    }

    private LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Failed to convert value of type java.lang.String to required type" +
                    " java.time.LocalDateTime; nested exception is java.time.format.DateTimeParseException: Text '"
                    + value + "' could not be parsed");
        }
    }
}