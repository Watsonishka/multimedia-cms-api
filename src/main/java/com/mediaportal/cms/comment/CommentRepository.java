package com.mediaportal.cms.comment;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByContentTypeAndContentIdOrderByCreatedAtAsc(
            ContentType contentType, String contentId);
}