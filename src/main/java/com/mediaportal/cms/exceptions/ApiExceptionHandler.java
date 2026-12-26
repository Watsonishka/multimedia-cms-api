package com.mediaportal.cms.exceptions;

import com.mediaportal.cms.episode.EpisodeNumberConflictException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException exception) {
        return ResponseEntity.status(exception.getStatusCode()).headers(exception.getHeaders())
                .body(new ApiError("METHOD_NOT_ALLOWED", "Этот HTTP-метод не поддерживается", List.of()));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return ResponseEntity.status(exception.getStatusCode()).headers(exception.getHeaders())
                .body(new ApiError("UNSUPPORTED_MEDIA_TYPE", "Отправьте тело запроса в формате JSON", List.of()));
    }

    @ExceptionHandler(EpisodeNumberConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleEpisodeNumberConflict(EpisodeNumberConflictException exception) {
        return new ApiError("EPISODE_NUMBER_CONFLICT", exception.getMessage(), List.of());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(ResourceNotFoundException exception) {
        return new ApiError("NOT_FOUND", exception.getMessage(), List.of());
    }

    @ExceptionHandler(CommentDeletedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleCommentDeleted(CommentDeletedException exception) {
        return new ApiError("COMMENT_DELETED", exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException exception) {
        List<FieldViolation> errors = exception.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
                .toList();

        return new ApiError("VALIDATION_ERROR", "Проверьте поля запроса", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadableBody() {
        return new ApiError("INVALID_BODY",
                "Тело запроса отсутствует или имеет неверный формат", List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidParameter(MethodArgumentTypeMismatchException exception) {
        return new ApiError("INVALID_PARAMETER", "Проверьте параметры запроса",
                List.of(new FieldViolation(exception.getName(), "Неверный формат")));
    }

    public record ApiError(String code, String message, List<FieldViolation> errors) {}

    public record FieldViolation(String field, String message) {}
}
