package ru.practicum.ewm.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewUserRequest {

    @NotBlank(message = "не может быть пустым")
    @Size(min = 2, max = 250, message = "должно быть от 2 до 250 символов")
    private String name;

    @NotBlank(message = "не может быть пустым")
    @Email(message = "должно быть корректным email адресом")
    @Size(min = 6, max = 254, message = "должно быть от 6 до 254 символов")
    private String email;
}