package com.mediaportal.cms.dtos;

import java.util.Date;
import java.util.List;

public record CommentResponseDto(
        String id,
        String contentType,
        String contentId,
        String author,
        String text,
        boolean deleted,
        Date createdAt,
        List<CommentReplyResponseDto> replies
) {
}