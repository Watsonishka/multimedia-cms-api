package com.mediaportal.cms.comment;

import com.mediaportal.cms.exceptions.ApiExceptionHandler.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/podcasts/{podcastId}/episodes/{episodeId}/comments")
@RequiredArgsConstructor
public class EpisodeCommentController {

    private final CommentService commentService;

    @ApiResponse(responseCode = "201", description = "Создано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto create(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId,
            @Valid @RequestBody CommentRequestDto dto
    ) {
        return commentService.create(
                CommentTarget.forEpisode(podcastId, episodeId), dto);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping
    public List<CommentResponseDto> getAll(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId
    ) {
        return commentService.getAll(
                CommentTarget.forEpisode(podcastId, episodeId));
    }

    @ApiResponse(responseCode = "201", description = "Создано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PostMapping("/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentReplyResponseDto addReply(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId,
            @PathVariable String commentId,
            @Valid @RequestBody CommentRequestDto dto
    ) {
        return commentService.addReply(
                CommentTarget.forEpisode(podcastId, episodeId), commentId, dto);
    }

    @ApiResponse(responseCode = "204", description = "Выполнено", content = @Content)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Комментарий удалён",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PatchMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId,
            @PathVariable String commentId,
            @Valid @RequestBody CommentUpdateRequestDto dto
    ) {
        commentService.edit(
                CommentTarget.forEpisode(podcastId, episodeId), commentId, dto);
    }

    @ApiResponse(responseCode = "204", description = "Выполнено", content = @Content)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId,
            @PathVariable String commentId
    ) {
        commentService.delete(CommentTarget.forEpisode(podcastId, episodeId), commentId);
    }
}
