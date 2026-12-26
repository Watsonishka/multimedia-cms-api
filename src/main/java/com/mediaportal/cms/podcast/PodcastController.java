package com.mediaportal.cms.podcast;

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
@RequestMapping("/api/podcasts")
@RequiredArgsConstructor
public class PodcastController {

    private final PodcastService podcastService;

    @ApiResponse(responseCode = "201", description = "Создано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponseDto create(@Valid @RequestBody PodcastCreateRequestDto dto) {return podcastService.create(dto);}

    @GetMapping
    public List<PodcastResponseDto> getAll() {
        return podcastService.getAll();
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/{id}")
    public PodcastResponseDto getById(@PathVariable UUID id) {
        return podcastService.getById(id);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PutMapping("/{id}")
    public PodcastResponseDto update(@PathVariable UUID id,
                                     @Valid @RequestBody PodcastRequestDto dto) {
        return podcastService.update(id, dto);
    }

    @ApiResponse(responseCode = "204", description = "Выполнено", content = @Content)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        podcastService.delete(id);
    }
}
