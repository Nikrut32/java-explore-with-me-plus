package ru.practicum.ewm.event.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCommentDto {

    @NotBlank(message = "Текст комментария не должен быть пустым")
    private String text;
}
