package com.mediaportal.cms.comment;

import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Document(collection = "comments")
public class Comment {

    @Id
    private String id;

    private ContentType contentType;

    private String contentId;

    private String author;

    private String text;

    private boolean deleted;

    private Date createdAt;

    private List<CommentReply> replies = new ArrayList<>();

}