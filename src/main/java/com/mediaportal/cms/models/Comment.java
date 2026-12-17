package com.mediaportal.cms.models;

import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Getter
@Setter
@Document(collection = "comments")
public class Comment {

    @Id
    private String id;

    private String contentType;

    private String contentId;

    private String author;

    private String text;

    private Date createdAt;
}