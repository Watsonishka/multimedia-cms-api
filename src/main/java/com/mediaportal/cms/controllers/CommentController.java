package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.CommentReplyResponseDto;
import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.dtos.CommentUpdateRequestDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.models.CommentTarget;
import com.mediaportal.cms.models.ContentType;
import com.mediaportal.cms.services.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/{resource:articles|videos|podcasts}/{contentId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto create(
            @PathVariable String resource,
            @PathVariable UUID contentId,
            @Valid @RequestBody CommentRequestDto dto
    ) {
        return commentService.create(CommentTarget.forContent(toContentType(resource), contentId), dto);
    }

    @GetMapping
    public List<CommentResponseDto> getAll(
            @PathVariable String resource,
            @PathVariable UUID contentId
    ) {
        return commentService.getAll(CommentTarget.forContent(toContentType(resource), contentId));
    }

    @PostMapping("/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentReplyResponseDto addReply(
            @PathVariable String resource,
            @PathVariable UUID contentId,
            @PathVariable String commentId,
            @Valid @RequestBody CommentRequestDto dto
    ) {
        return commentService.addReply(CommentTarget.forContent(toContentType(resource), contentId), commentId, dto);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable String resource,
            @PathVariable UUID contentId,
            @PathVariable String commentId
    ) {
        commentService.delete(CommentTarget.forContent(toContentType(resource), contentId), commentId);
    }

    @PatchMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void edit(
            @PathVariable String resource,
            @PathVariable UUID contentId,
            @PathVariable String commentId,
            @Valid @RequestBody CommentUpdateRequestDto dto
    ) {
        commentService.edit(CommentTarget.forContent(toContentType(resource), contentId), commentId, dto);
    }

    private ContentType toContentType(String resource) {
        return switch (resource) {
            case "articles" -> ContentType.ARTICLE;
            case "videos" -> ContentType.VIDEO;
            case "podcasts" -> ContentType.PODCAST;
            default -> throw new ResourceNotFoundException(
                    "Тип материала не найден: " + resource);
        };
    }
}