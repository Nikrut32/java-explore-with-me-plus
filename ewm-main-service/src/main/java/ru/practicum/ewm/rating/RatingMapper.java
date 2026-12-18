package ru.practicum.ewm.rating;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.event.dal.mappers.EventMapper;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.model.User;
import ru.practicum.ewm.rating.dto.RatingDto;
import ru.practicum.ewm.rating.model.Rating;
import ru.practicum.ewm.rating.model.RatingType;

@Component
@RequiredArgsConstructor
public class RatingMapper {

    private final EventMapper eventMapper;

    public Rating toRating(User user, Event event, RatingType type) {
        return new Rating(
                null,
                user,
                event,
                type
        );
    }

    public RatingDto toRatingDto(Rating rating) {
        return new RatingDto(
                rating.getId(),
                rating.getUser().getId(),
                rating.getEvent().getId(),
                rating.getRatingType()
        );
    }
}
