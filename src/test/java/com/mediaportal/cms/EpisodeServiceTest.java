package com.mediaportal.cms;

import com.mediaportal.cms.episode.EpisodeRequestDto;
import com.mediaportal.cms.episode.EpisodeNumberConflictException;
import com.mediaportal.cms.episode.EpisodeResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.episode.EpisodeMapper;
import com.mediaportal.cms.episode.Episode;
import com.mediaportal.cms.podcast.Podcast;
import com.mediaportal.cms.episode.EpisodeRepository;
import com.mediaportal.cms.podcast.PodcastRepository;
import com.mediaportal.cms.episode.EpisodeService;
import org.junit.jupiter.api.Test;
import org.hibernate.exception.ConstraintViolationException;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EpisodeServiceTest {

    private final EpisodeRepository episodes = mock(EpisodeRepository.class);
    private final PodcastRepository podcasts = mock(PodcastRepository.class);
    private final EpisodeService service = new EpisodeService(
            episodes, podcasts, new EpisodeMapper());

    @Test
    void assignsNumberThreeWhenMaximumIsTwo() {
        UUID podcastId = UUID.randomUUID();
        Podcast podcast = new Podcast();
        podcast.setId(podcastId);

        when(podcasts.findById(podcastId)).thenReturn(Optional.of(podcast));
        when(episodes.findMaxNumberByPodcastId(podcastId)).thenReturn(2);
        when(episodes.save(any(Episode.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EpisodeResponseDto response = service.create(podcastId, episodeRequest());

        ArgumentCaptor<Episode> captor = ArgumentCaptor.forClass(Episode.class);
        verify(episodes).save(captor.capture());
        assertEquals(3, captor.getValue().getNumber());
        assertSame(podcast, captor.getValue().getPodcast());
        assertEquals(3, response.getNumber());
        assertEquals(podcastId, response.getPodcastId());
    }

    @Test
    void reportsConflictWhenEpisodeNumberIsAlreadyTaken() {
        UUID podcastId = UUID.randomUUID();
        when(podcasts.findById(podcastId)).thenReturn(Optional.of(new Podcast()));
        when(episodes.findMaxNumberByPodcastId(podcastId)).thenReturn(2);
        ConstraintViolationException violation = new ConstraintViolationException(
                "Duplicate key", new SQLException("Duplicate key", "23505"),
                "episodes_podcast_id_number_key");
        when(episodes.save(any(Episode.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate episode number", violation));

        EpisodeNumberConflictException conflict = assertThrows(EpisodeNumberConflictException.class,
                () -> service.create(podcastId, episodeRequest()));

        assertEquals("Номер эпизода 3 уже занят в этом подкасте", conflict.getMessage());
    }

    @Test
    void doesNotSaveEpisodeWhenPodcastIsMissing() {
        UUID podcastId = UUID.randomUUID();
        when(podcasts.findById(podcastId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(podcastId, episodeRequest()));

        verify(episodes, never()).save(any(Episode.class));
    }

    private EpisodeRequestDto episodeRequest() {
        EpisodeRequestDto dto = new EpisodeRequestDto();
        dto.setHeader("Третий выпуск");
        dto.setUrl("https://example.com/audio/03.mp3");
        dto.setDuration(Duration.ofMinutes(12));
        return dto;
    }
}
