package com.mediaportal.cms.episode;

import com.mediaportal.cms.exceptions.ApiExceptionHandler.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@RequiredArgsConstructor
public class EpisodeController {

    private final EpisodeService episodeService;

    @ApiResponse(responseCode = "201", description = "Создано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Номер эпизода уже занят",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EpisodeResponseDto create(@PathVariable UUID podcastId,
                                     @Valid @RequestBody EpisodeRequestDto dto) {
        return episodeService.create(podcastId, dto);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping
    public List<EpisodeResponseDto> getAll(@PathVariable UUID podcastId) {
        return episodeService.getAllByPodcastId(podcastId);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/{id}")
    public EpisodeResponseDto getById(@PathVariable UUID podcastId, @PathVariable UUID id ) {
        return episodeService.getById(podcastId, id);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PutMapping("/{id}")
    public EpisodeResponseDto update(@PathVariable UUID podcastId,
                                     @PathVariable UUID id,
                                     @Valid @RequestBody EpisodeRequestDto dto) {
        return episodeService.update(podcastId, id, dto);
    }

    @ApiResponse(responseCode = "204", description = "Выполнено", content = @Content)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID podcastId, @PathVariable UUID id) {
        episodeService.delete(podcastId, id);
    }
}
