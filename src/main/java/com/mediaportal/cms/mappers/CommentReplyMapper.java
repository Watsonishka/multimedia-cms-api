package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.CommentReplyResponseDto;
import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.models.CommentReply;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class CommentReplyMapper {

    private static final String DELETED_TEXT = "Комментарий удалён";

    public CommentReply toEntity(CommentRequestDto dto, String id, Date createdAt) {
        CommentReply reply = new CommentReply();
        reply.setId(id);
        reply.setAuthor(dto.author());
        reply.setText(dto.text());
        reply.setCreatedAt(createdAt);
        return reply;
    }

    public CommentReplyResponseDto toResponseDto(CommentReply reply) {
        return new CommentReplyResponseDto(
                reply.getId(),
                reply.getAuthor(),
                visibleText(reply.getText(), reply.isDeleted()),
                reply.isDeleted(),
                reply.getCreatedAt(),
                toResponseDtos(reply.getReplies())
        );
    }

    public List<CommentReplyResponseDto> toResponseDtos(List<CommentReply> replies) {
        return replies.stream()
                .map(this::toResponseDto)
                .toList();
    }

    static String visibleText(String text, boolean deleted) {
        return deleted ? DELETED_TEXT : text;
    }
}