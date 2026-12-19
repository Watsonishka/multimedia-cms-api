package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.CommentReplyResponseDto;
import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.dtos.CommentUpdateRequestDto;
import com.mediaportal.cms.models.CommentTarget;
import com.mediaportal.cms.services.CommentService;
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

    @GetMapping
    public List<CommentResponseDto> getAll(
            @PathVariable UUID podcastId,
            @PathVariable UUID episodeId
    ) {
        return commentService.getAll(
                CommentTarget.forEpisode(podcastId, episodeId));
    }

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