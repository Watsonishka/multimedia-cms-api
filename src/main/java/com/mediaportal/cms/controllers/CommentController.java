package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.services.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/articles/{articleId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto create(@PathVariable UUID articleId,
                                     @Valid @RequestBody CommentRequestDto dto) {
        return commentService.createForArticle(articleId, dto);
    }

    @GetMapping
    public List<CommentResponseDto> getAll(@PathVariable UUID articleId) {
        return commentService.getForArticle(articleId);
    }
}