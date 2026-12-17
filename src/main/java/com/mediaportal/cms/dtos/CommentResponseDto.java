package com.mediaportal.cms.dtos;

import java.util.Date;

public record CommentResponseDto(
        String id,
        String contentType,
        String contentId,
        String author,
        String text,
        Date createdAt
) {
}