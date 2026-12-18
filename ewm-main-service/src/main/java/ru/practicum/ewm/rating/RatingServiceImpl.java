package ru.practicum.ewm.rating;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.event.model.EventState;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.model.User;
import ru.practicum.ewm.rating.dto.RatingDto;
import ru.practicum.ewm.rating.dto.NewRatingRequest;
import ru.practicum.ewm.rating.model.Rating;
import ru.practicum.ewm.rating.model.RatingType;
import ru.practicum.ewm.user.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RatingMapper ratingMapper;

    @Override
    public RatingDto putUserRatingToEvent(Long userId, Long eventId, NewRatingRequest type) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + userId + " не найден"));

        if (event.getState() != EventState.PUBLISHED)
            throw new ConflictException("Событие еще не опубликовано");

        RatingType ratingType = type.getRatingType();
        Rating rating = ratingRepository.findByEventIdAndUserId(eventId, userId)
                .orElseGet(() -> ratingMapper.toRating(user, event, ratingType));

        rating.setRatingType(ratingType);
        return ratingMapper.toRatingDto(ratingRepository.save(rating));
    }

    @Override
    public void deleteUserRatingFromEvent(Long userId, Long eventId) {
        Long deletedElements = ratingRepository.deleteByEventIdAndUserId(eventId, userId);
        if (deletedElements == 0) throw new NotFoundException("Рейтинг пользователя " + userId
                + " для события " + eventId + " не найден");
    }

    @Override
    public RatingDto getUserEventRating(Long userId, Long eventId) {
        return ratingMapper.toRatingDto(ratingRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new NotFoundException("Событие с id " + eventId + " не найдено")));
    }

    @Override
    public Long getEventRating(Long eventId) {
        Long likes = ratingRepository.countByEventIdAndRatingType(eventId, RatingType.LIKE);
        Long dislikes = ratingRepository.countByEventIdAndRatingType(eventId, RatingType.DISLIKE);
        return likes - dislikes;
    }

    @Override
    public Map<Long, Long> getEventsRating(List<Long> eventIds) {
        if (eventIds.isEmpty())
            return Map.of();

        var likes = ratingRepository
                .getRatingsByRatingType(eventIds, RatingType.LIKE);
        var dislikes = ratingRepository
                .getRatingsByRatingType(eventIds, RatingType.DISLIKE);

        Map<Long, Long> stats = new HashMap<>();
        for (var like : likes) {
            stats.put(like.getEventId(), like.getCnt());
        }

        for (var dislike : dislikes) {
            Long key = dislike.getEventId();
            stats.put(key, stats.getOrDefault(key, 0L) - dislike.getCnt());
        }

        return stats;
    }
}
