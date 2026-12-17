package ru.practicum.ewm.event.service;

import ru.practicum.ewm.event.dto.CommentDto;
import ru.practicum.ewm.event.dto.CreateCommentDto;

import java.util.List;

public interface CommentService {
    CommentDto addComment(CreateCommentDto commentDto, Long userId, Long eventId);

    List<CommentDto> getAllCommentsToEvent (long eventId);

    CommentDto getCommentById(Long commentId);
}
