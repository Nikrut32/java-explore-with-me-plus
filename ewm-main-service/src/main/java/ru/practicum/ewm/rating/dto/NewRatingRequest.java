package ru.practicum.ewm.rating.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.practicum.ewm.rating.model.RatingType;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NewRatingRequest {

    @NotNull(message = "Rating type can't be empty")
    private RatingType ratingType;
}
