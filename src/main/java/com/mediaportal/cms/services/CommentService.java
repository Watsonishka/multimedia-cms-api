package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.models.Comment;
import com.mediaportal.cms.repositories.ArticleRepository;
import com.mediaportal.cms.repositories.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private static final String ARTICLE = "ARTICLE";

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;

    public CommentResponseDto createForArticle(UUID articleId, CommentRequestDto dto) {
        requireArticle(articleId);

        Comment comment = new Comment();
        comment.setContentType(ARTICLE);
        comment.setContentId(articleId.toString());
        comment.setAuthor(dto.author());
        comment.setText(dto.text());
        comment.setCreatedAt(new Date());

        return toResponseDto(commentRepository.save(comment));
    }

    public List<CommentResponseDto> getForArticle(UUID articleId) {
        requireArticle(articleId);

        return commentRepository
                .findByContentTypeAndContentIdOrderByCreatedAtAsc(
                        ARTICLE, articleId.toString())
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    private void requireArticle(UUID articleId) {
        if (!articleRepository.existsById(articleId)) {
            throw new ResourceNotFoundException("Статья не найдена: " + articleId);
        }
    }

    private CommentResponseDto toResponseDto(Comment comment) {
        return new CommentResponseDto(
                comment.getId(),
                comment.getContentType(),
                comment.getContentId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getCreatedAt()
        );
    }
}