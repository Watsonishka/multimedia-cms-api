package com.mediaportal.cms.article;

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
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @ApiResponse(responseCode = "201", description = "Создано", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponseDto create(@Valid @RequestBody ArticleRequestDto dto) {
        return articleService.create(dto);
    }

    @GetMapping
    public List<ArticleResponseDto> getAll() {
        return articleService.getAll();
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @GetMapping("/{id}")
    public ArticleResponseDto getById(@PathVariable UUID id) {
        return articleService.getById(id);
    }

    @ApiResponse(responseCode = "200", description = "Успешно", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "415", description = "Ожидается тело запроса в формате JSON",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @PutMapping("/{id}")
    public ArticleResponseDto update(@PathVariable UUID id, @Valid @RequestBody ArticleRequestDto dto) {
        return articleService.update(id, dto);
    }

    @ApiResponse(responseCode = "204", description = "Выполнено", content = @Content)
    @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Ресурс не найден",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        articleService.delete(id);
    }
}
