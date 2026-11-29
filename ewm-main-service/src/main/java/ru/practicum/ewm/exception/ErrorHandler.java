package ru.practicum.ewm.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ErrorHandler {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(NotFoundException e) {
        log.warn("404 Not Found: {}", e.getMessage());
        return buildError(e.getMessage(), "The required object was not found.", "NOT_FOUND");
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleConflict(ConflictException e) {
        log.warn("409 Conflict: {}", e.getMessage());
        return buildError(e.getMessage(), "For the requested operation the conditions are not met.", "CONFLICT");
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleForbidden(ForbiddenException e) {
        log.warn("409 Forbidden: {}", e.getMessage());
        return buildError(e.getMessage(), "For the requested operation the conditions are not met.", "FORBIDDEN");
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleBadRequest(BadRequestException e) {
        log.warn("400 Bad Request: {}", e.getMessage());
        return buildError(e.getMessage(), "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> String.format("Field: %s. Error: %s. Value: %s",
                        fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()))
                .collect(Collectors.joining("; "));
        log.warn("400 Validation error: {}", message);
        return buildError(message, "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(v -> String.format("Field: %s. Error: %s. Value: %s",
                        lastSegment(v.getPropertyPath().toString()),
                        v.getMessage(),
                        v.getInvalidValue()))
                .collect(Collectors.joining("; "));
        log.warn("400 Constraint violation: {}", message);
        return buildError(message, "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("400 Missing parameter: {}", e.getMessage());
        return buildError(e.getMessage(), "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String type = e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown";
        String message = String.format(
                "Failed to convert value of type java.lang.String to required type %s; nested exception is java.lang.NumberFormatException: For input string: %s",
                type, e.getValue());
        log.warn("400 Type mismatch: {}", message);
        return buildError(message, "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("400 Not readable: {}", e.getMessage());
        return buildError(e.getMessage(), "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(DateTimeParseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleDateTimeParse(DateTimeParseException e) {
        log.warn("400 DateTime parse: {}", e.getMessage());
        return buildError(e.getMessage(), "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleIllegalArgument(IllegalArgumentException e) {
        log.warn("400 Illegal argument: {}", e.getMessage());
        return buildError(e.getMessage(), "Incorrectly made request.", "BAD_REQUEST");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("409 Data integrity violation: {}", e.getMessage());
        return buildError(
                "could not execute statement; SQL [n/a]; nested exception is org.hibernate.exception.ConstraintViolationException: could not execute statement",
                "Integrity constraint has been violated.",
                "CONFLICT");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleInternal(Exception e) {
        log.error("500 Internal Server Error", e);
        return buildError(e.getMessage(), "Unexpected error occurred.", "INTERNAL_SERVER_ERROR");
    }

    private ApiError buildError(String message, String reason, String status) {
        return ApiError.builder()
                .message(message)
                .reason(reason)
                .status(status)
                .timestamp(LocalDateTime.now().format(FORMATTER))
                .errors(Collections.emptyList())
                .build();
    }

    private String lastSegment(String path) {
        int idx = path.lastIndexOf('.');
        return idx >= 0 ? path.substring(idx + 1) : path;
    }
}