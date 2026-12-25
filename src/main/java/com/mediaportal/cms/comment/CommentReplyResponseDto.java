package com.mediaportal.cms.comment;

import java.util.Date;
import java.util.List;

public record CommentReplyResponseDto(

        String id,

        String author,

        String text,

        boolean deleted,

        Date createdAt,

        List<CommentReplyResponseDto> replies

) {
}