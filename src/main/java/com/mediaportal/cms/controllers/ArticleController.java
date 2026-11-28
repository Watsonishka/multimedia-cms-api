package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.ArticleRequestDto;
import com.mediaportal.cms.dtos.ArticleResponseDto;
import com.mediaportal.cms.services.ArticleService;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponseDto create(@Valid @RequestBody ArticleRequestDto dto) {
        return articleService.create(dto);
    }

    @GetMapping
    public List<ArticleResponseDto> getAll() {
        return articleService.getAll();
    }

    @GetMapping("/{id}")
    public ArticleResponseDto getById(@PathVariable UUID id) {
        return articleService.getById(id);
    }

    @PutMapping("/{id}")
    public ArticleResponseDto update(@PathVariable UUID id,
                                     @Valid @RequestBody ArticleRequestDto dto) {
        return articleService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        articleService.delete(id);
    }
}
