package ru.practicum.ewm.event.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.ewm.event.dto.CommentDto;
import ru.practicum.ewm.event.dto.CreateCommentDto;
import ru.practicum.ewm.event.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/events/comment")
@RequiredArgsConstructor
@Validated
public class CommentEventController {

    private final CommentService commentService;

    @GetMapping("/{eventId}")
    public List<CommentDto> getComments(@PathVariable Long eventId) {
        return commentService.getAllCommentsToEvent(eventId);
    }

    @GetMapping("/one/{commentId}")
    public CommentDto getComment(@PathVariable Long commentId) {
        return commentService.getCommentById(commentId);
    }

    @PostMapping("/{eventId}")
    public CommentDto createComment(@PathVariable Long eventId,
                                    @RequestBody @Valid CreateCommentDto createCommentDto,
                                    @RequestHeader("X-Sharer-User-Id") Long userId) {
        return commentService.addComment(createCommentDto, userId, eventId);

    }
}
