package ru.practicum.ewm.user.dal.mappers;

import org.springframework.stereotype.Component;
import ru.practicum.ewm.model.User;
import ru.practicum.ewm.user.dto.UserDto;
import ru.practicum.ewm.user.dto.UserShortDto;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        return UserDto.builder().id(user.getId()).name(user.getName()).email(user.getEmail()).build();
    }

    public UserShortDto toShortDto(User user) {
        return UserShortDto.builder().id(user.getId()).name(user.getName()).build();
    }

    public User toEntity(UserDto userDto) {
        return User.builder().id(userDto.getId()).name(userDto.getName()).email(userDto.getEmail()).build();
    }
}
