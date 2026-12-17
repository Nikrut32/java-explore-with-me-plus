package ru.practicum.ewm.event.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.ewm.event.dal.mappers.CommentMapper;
import ru.practicum.ewm.event.dto.CommentDto;
import ru.practicum.ewm.event.dto.CreateCommentDto;
import ru.practicum.ewm.event.model.Comment;
import ru.practicum.ewm.event.model.Event;
import ru.practicum.ewm.event.repository.CommentRepository;
import ru.practicum.ewm.event.repository.EventRepository;
import ru.practicum.ewm.exception.ConflictException;
import ru.practicum.ewm.exception.NotFoundException;
import ru.practicum.ewm.model.User;
import ru.practicum.ewm.user.UserRepository;
import ru.practicum.ewm.user.dal.mappers.UserMapper;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final UserMapper userMapper;

    @Transactional
    public CommentDto addComment(CreateCommentDto commentDto, Long userId, Long eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new NotFoundException("Ивент c id: " + eventId + " не был найден"));
        User user  = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("Пользователь с id: " + userId + " не был найден"));

        if (event.getInitiator().getId().equals(userId)) {
            throw new ConflictException("Пользователь не может оставлять комментарии под своим ивентом");
        }

        Comment comment = commentRepository.save(commentMapper.toEntity(commentDto.getText(),  user, event));
        return commentMapper.toDto(comment, userMapper.toShortDto(comment.getUser()));
    };

    public List<CommentDto> getAllCommentsToEvent (long eventId) {
        return commentRepository.findAllByEventIdWithUser(eventId).stream()
                .map(comment -> commentMapper.toDto(comment, userMapper.toShortDto(comment.getUser())))
                .toList();
    }

    public CommentDto getCommentById(Long commentId) {
        Comment comment = commentRepository.findById(commentId).orElseThrow(() -> new NotFoundException("Комментарий c id: " + commentId + " не был найден"));
        return commentMapper.toDto(comment, userMapper.toShortDto(comment.getUser()));
    }
}
