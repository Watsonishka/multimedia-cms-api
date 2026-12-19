package com.mediaportal.cms.dtos;

import com.mediaportal.cms.models.ContentType;

import java.util.Date;
import java.util.List;

public record CommentResponseDto(

        String id,

        ContentType contentType,

        String contentId,

        String author,

        String text,

        boolean deleted,

        Date createdAt,

        List<CommentReplyResponseDto> replies
) {
}