package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.models.Comment;
import com.mediaportal.cms.models.ContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class CommentMapper {

    private final CommentReplyMapper commentReplyMapper;

    public Comment toEntity(
            CommentRequestDto dto, ContentType contentType, String contentId, Date createdAt
    ) {
        Comment comment = new Comment();
        comment.setContentType(contentType);
        comment.setContentId(contentId);
        comment.setAuthor(dto.author());
        comment.setText(dto.text());
        comment.setCreatedAt(createdAt);
        return comment;
    }

    public CommentResponseDto toResponseDto(Comment comment) {
        return new CommentResponseDto(
                comment.getId(),
                comment.getContentType(),
                comment.getContentId(),
                comment.getAuthor(),
                CommentReplyMapper.visibleText(comment.getText(), comment.isDeleted()),
                comment.isDeleted(),
                comment.getCreatedAt(),
                commentReplyMapper.toResponseDtos(comment.getReplies())
        );
    }
}