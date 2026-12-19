package com.mediaportal.cms;

import com.mediaportal.cms.dtos.CommentRequestDto;
import com.mediaportal.cms.dtos.CommentResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.CommentMapper;
import com.mediaportal.cms.mappers.CommentReplyMapper;
import com.mediaportal.cms.models.Comment;
import com.mediaportal.cms.models.CommentTarget;
import com.mediaportal.cms.models.ContentType;
import com.mediaportal.cms.repositories.ArticleRepository;
import com.mediaportal.cms.repositories.CommentRepository;
import com.mediaportal.cms.repositories.EpisodeRepository;
import com.mediaportal.cms.repositories.PodcastRepository;
import com.mediaportal.cms.repositories.VideoRepository;
import com.mediaportal.cms.services.CommentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    private static final CommentRequestDto REQUEST =
            new CommentRequestDto("Мария Иванова", "Тестовый комментарий");

    private final VideoRepository videos = mock(VideoRepository.class);
    private final PodcastRepository podcasts = mock(PodcastRepository.class);
    private final ArticleRepository articles = mock(ArticleRepository.class);
    private final CommentRepository comments = mock(CommentRepository.class);
    private final MongoTemplate mongoTemplate = mock(MongoTemplate.class);
    private final EpisodeRepository episodes = mock(EpisodeRepository.class);

    private final CommentReplyMapper replyMapper = new CommentReplyMapper();
    private final CommentService service = new CommentService(
            videos, podcasts, articles, comments, mongoTemplate,
            new CommentMapper(replyMapper), replyMapper, episodes
    );

    @ParameterizedTest(name = "Создание комментария для {0}")
    @EnumSource(ContentType.class)
    void savesCommentWithCorrectContentType(ContentType type) {
        UUID contentId = UUID.randomUUID();
        UUID podcastId = UUID.randomUUID();

        CommentTarget target = type == ContentType.EPISODE
                ? CommentTarget.forEpisode(podcastId, contentId)
                : CommentTarget.forContent(type, contentId);

        switch (type) {
            case ARTICLE -> when(articles.existsById(contentId)).thenReturn(true);
            case VIDEO -> when(videos.existsById(contentId)).thenReturn(true);
            case PODCAST -> when(podcasts.existsById(contentId)).thenReturn(true);
            case EPISODE -> when(episodes.existsByIdAndPodcast_Id(contentId, podcastId))
                    .thenReturn(true);
        }

        when(comments.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId("507f1f77bcf86cd799439011");
            return comment;
        });

        CommentResponseDto response = service.create(target, REQUEST);

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(comments).save(captor.capture());
        Comment saved = captor.getValue();

        switch (type) {
            case ARTICLE -> verify(articles).existsById(contentId);
            case VIDEO -> verify(videos).existsById(contentId);
            case PODCAST -> verify(podcasts).existsById(contentId);
            case EPISODE -> verify(episodes).existsByIdAndPodcast_Id(contentId, podcastId);
        }

        assertEquals(type, saved.getContentType());
        assertEquals(contentId.toString(), saved.getContentId());
        assertEquals(REQUEST.author(), saved.getAuthor());
        assertEquals(REQUEST.text(), saved.getText());
        assertNotNull(saved.getCreatedAt());
        assertFalse(saved.isDeleted());
        assertTrue(saved.getReplies().isEmpty());

        assertEquals(saved.getId(), response.id());
        assertEquals(type, response.contentType());
        assertEquals(contentId.toString(), response.contentId());
    }

    @Test
    void doesNotWriteToMongoWhenPodcastIsMissing() {
        UUID podcastId = UUID.randomUUID();
        when(podcasts.existsById(podcastId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.create(
                CommentTarget.forContent(ContentType.PODCAST, podcastId), REQUEST));

        verify(podcasts).existsById(podcastId);
        verifyNoInteractions(articles, videos, episodes, comments, mongoTemplate);
    }

    @Test
    void doesNotWriteToMongoWhenEpisodeDoesNotBelongToPodcast() {
        UUID podcastId = UUID.randomUUID();
        UUID episodeId = UUID.randomUUID();
        when(episodes.existsByIdAndPodcast_Id(episodeId, podcastId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.create(
                CommentTarget.forEpisode(podcastId, episodeId), REQUEST));

        verify(episodes).existsByIdAndPodcast_Id(episodeId, podcastId);
        verifyNoInteractions(articles, videos, podcasts, comments, mongoTemplate);
    }
}