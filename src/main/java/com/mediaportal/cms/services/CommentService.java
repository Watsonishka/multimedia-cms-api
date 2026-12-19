package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.CommentReplyResponseDto;
import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.dtos.CommentUpdateRequestDto;
import com.mediaportal.cms.exceptions.CommentDeletedException;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.CommentMapper;
import com.mediaportal.cms.mappers.CommentReplyMapper;
import com.mediaportal.cms.models.Comment;
import com.mediaportal.cms.models.CommentReply;
import com.mediaportal.cms.models.CommentTarget;
import com.mediaportal.cms.models.ContentType;
import com.mediaportal.cms.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final MongoTemplate mongoTemplate;
    private final CommentMapper commentMapper;
    private final CommentReplyMapper commentReplyMapper;
    private final EpisodeRepository episodeRepository;

    public CommentResponseDto create(CommentTarget target, CommentRequestDto dto) {
        requireContent(target);
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        Comment comment = commentMapper.toEntity(dto, contentType, contentId.toString(), new Date());
        return commentMapper.toResponseDto(commentRepository.save(comment));
    }

    public List<CommentResponseDto> getAll(CommentTarget target) {
        requireContent(target);
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        return findRoots(contentType, contentId).stream()
                .map(commentMapper::toResponseDto)
                .toList();
    }

    public CommentReplyResponseDto addReply(CommentTarget target, String commentId, CommentRequestDto dto) {
        requireContent(target);
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        CommentLocation location = findCommentLocation(contentType, contentId, commentId);
        CommentReply reply = commentReplyMapper.toEntity(dto, UUID.randomUUID().toString(), new Date());
        Update update = new Update().push(location.field("replies"), reply);
        updateComment(contentType, contentId, commentId, location, update);
        return commentReplyMapper.toResponseDto(reply);
    }

    public void delete(CommentTarget target, String commentId) {
        requireContent(target);
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        CommentLocation location = findCommentLocation(contentType, contentId, commentId);

        Update update = new Update()
                .set(location.field("deleted"), true)
                .unset(location.field("text"));
        updateComment(contentType, contentId, commentId, location, update);
    }

    public void edit(CommentTarget target, String commentId, CommentUpdateRequestDto dto) {
        requireContent(target);
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        CommentLocation location = findCommentLocation(contentType, contentId, commentId);

        Query query = rootCommentQuery(contentType, contentId, location)
                .addCriteria(Criteria.where(location.field("deleted")).ne(true));
        Update update = new Update().set(location.field("text"), dto.text());

        long matchedCount = mongoTemplate
                .updateFirst(query, update, Comment.class)
                .getMatchedCount();

        if (matchedCount > 0) {
            return;
        }

        Query deletedQuery = rootCommentQuery(contentType, contentId, location)
                .addCriteria(Criteria.where(location.field("deleted")).is(true));

        if (mongoTemplate.exists(deletedQuery, Comment.class)) {
            throw new CommentDeletedException("Удалённый комментарий нельзя редактировать: " + commentId);
        }
        throw commentNotFound(contentType, contentId, commentId);
    }

    private void requireContent(CommentTarget target) {
        ContentType contentType = target.contentType();
        UUID contentId = target.contentId();

        boolean exists = switch (contentType) {
            case ARTICLE -> articleRepository.existsById(contentId);
            case VIDEO -> videoRepository.existsById(contentId);
            case PODCAST -> podcastRepository.existsById(contentId);
            case EPISODE -> target.podcastId() != null
                    && episodeRepository.existsByIdAndPodcast_Id(contentId, target.podcastId());
        };

        if (!exists) {
            if (contentType == ContentType.EPISODE) {
                throw new ResourceNotFoundException(
                        "Эпизод " + contentId + " не найден в подкасте " + target.podcastId());
            }

            throw new ResourceNotFoundException(
                    "Материал " + contentType + " не найден: " + contentId);
        }
    }

    private List<Comment> findRoots(ContentType contentType, UUID contentId) {
        return commentRepository.findByContentTypeAndContentIdOrderByCreatedAtAsc(contentType, contentId.toString());
    }

    private String findReplyPath(List<CommentReply> replies, String commentId, String arrayPath) {
        for (int index = 0; index < replies.size(); index++) {
            CommentReply reply = replies.get(index);
            String replyPath = arrayPath + "." + index;

            if (commentId.equals(reply.getId())) {
                return replyPath;
            }

            String nestedPath = findReplyPath(reply.getReplies(), commentId, replyPath + ".replies");
            if (nestedPath != null) {
                return nestedPath;
            }
        }
        return null;
    }

    private CommentLocation findCommentLocation(ContentType contentType, UUID contentId, String commentId) {
        for (Comment root : findRoots(contentType, contentId)) {
            if (commentId.equals(root.getId())) {
                return new CommentLocation(root.getId(), "");
            }

            String path = findReplyPath(root.getReplies(), commentId, "replies");
            if (path != null) {
                return new CommentLocation(root.getId(), path);
            }
        }
        throw commentNotFound(contentType, contentId, commentId);
    }

    private void updateComment(ContentType contentType, UUID contentId, String commentId, CommentLocation location, Update update) {
        Query query = rootCommentQuery(contentType, contentId, location);

        if (mongoTemplate.updateFirst(query, update, Comment.class).getMatchedCount() == 0) {
            throw commentNotFound(contentType, contentId, commentId);
        }
    }

    private Query rootCommentQuery(ContentType contentType, UUID contentId, CommentLocation location) {
        return Query.query(Criteria.where("id").is(location.rootId())
                .and("contentType").is(contentType)
                .and("contentId").is(contentId.toString()));
    }

    private ResourceNotFoundException commentNotFound( ContentType contentType, UUID contentId, String commentId) {
        return new ResourceNotFoundException(
                "Комментарий " + commentId + " не найден у материала "
                        + contentType + " " + contentId);
    }

    private record CommentLocation(String rootId, String path) {
        String field(String name) {
            return path.isEmpty() ? name : path + "." + name;
        }
    }
}