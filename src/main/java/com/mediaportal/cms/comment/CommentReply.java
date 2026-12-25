package com.mediaportal.cms.comment;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CommentReply {

    @Id
    private String id;

    private String author;

    private String text;

    private boolean deleted;

    private Date createdAt;

    private List<CommentReply> replies = new ArrayList<>();
}