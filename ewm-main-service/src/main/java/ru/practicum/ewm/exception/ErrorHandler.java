package ru.practicum.ewm.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Collections;

@Slf4j
@RestControllerAdvice
public class ErrorHandler {


    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public TextError handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        String message = String.format("Отсутствует обязательный параметр запроса: %s", e.getParameterName());
        log.warn("400 Bad Request: {}", message);
        return TextError.builder().errors(Collections.emptyList()).message(message).reason("Некорректно составленный запрос.").status(HttpStatus.BAD_REQUEST.name()).timestamp(LocalDateTime.now()).build();
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public TextError handleNotFound(NotFoundException e) {
        String message = e.getMessage() != null ? e.getMessage() : "Запрашиваемый объект не найден";
        log.warn("404 Not Found: {}", message);
        return TextError.builder().errors(Collections.emptyList()).message(message).reason("Требуемый объект не найден.").status(HttpStatus.NOT_FOUND.name()).timestamp(LocalDateTime.now()).build();
    }
}