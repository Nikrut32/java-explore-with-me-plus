package ru.practicum.ewm.rating;

import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.rating.dto.RatingDto;
import ru.practicum.ewm.rating.dto.NewRatingRequest;

import java.util.List;
import java.util.Map;

@Transactional(readOnly = true)
public interface RatingService {

    @Transactional
    RatingDto putUserRatingToEvent(Long userId, Long eventId, NewRatingRequest type);

    @Transactional
    void deleteUserRatingFromEvent(Long userId, Long eventId);

    RatingDto getUserEventRating(Long userId, Long eventId);

    Long getEventRating(Long eventId);

    Map<Long, Long> getEventsRating(List<Long> eventIds);
}
