package com.mediaportal.cms.comment;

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