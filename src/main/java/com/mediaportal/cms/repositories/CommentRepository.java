package com.mediaportal.cms.repositories;

import com.mediaportal.cms.models.Comment;
import com.mediaportal.cms.models.ContentType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByContentTypeAndContentIdOrderByCreatedAtAsc(
            ContentType contentType, String contentId);
}