package ru.practicum.ewm.rating;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.ewm.rating.dto.RatingDto;
import ru.practicum.ewm.rating.dto.NewRatingRequest;

@RestController
@RequestMapping("/users/{userId}/events/{eventId}/rating")
@RequiredArgsConstructor
public class PrivateRatingController {

    private final RatingService ratingService;

    @PutMapping
    public RatingDto putUserRatingToEvent(@PathVariable Long userId,
                                          @PathVariable Long eventId,
                                          @RequestBody @Valid NewRatingRequest type) {
        return ratingService.putUserRatingToEvent(userId, eventId, type);
    }

    @GetMapping
    public RatingDto getUserEventRating(@PathVariable Long userId,
                                        @PathVariable Long eventId) {
        return ratingService.getUserEventRating(userId, eventId);
    }

    @DeleteMapping
    public void deleteUserRatingFromEvent(@PathVariable Long userId,
                                          @PathVariable Long eventId) {
        ratingService.deleteUserRatingFromEvent(userId, eventId);
    }
}
