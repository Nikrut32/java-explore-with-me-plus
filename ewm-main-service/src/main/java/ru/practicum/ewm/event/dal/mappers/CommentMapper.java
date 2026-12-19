package ru.practicum.ewm.event.dal.mappers;

import org.springframework.stereotype.Component;
import ru.practicum.ewm.event.dto.CommentDto;
import ru.practicum.ewm.event.model.Comment;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.model.User;
import ru.practicum.ewm.user.dto.UserShortDto;

@Component
public class CommentMapper {

    public CommentDto toDto(Comment comment, UserShortDto user) {
        return CommentDto.builder().id(comment.getId()).text(comment.getText()).user(user).build();
    }

    public Comment toEntity(String text, User user, Event event) {
        return Comment.builder().text(text).user(user).event(event).build();
    }
}
