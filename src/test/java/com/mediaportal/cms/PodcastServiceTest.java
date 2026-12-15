package com.mediaportal.cms;

import com.mediaportal.cms.dtos.EpisodeRequestDto;
import com.mediaportal.cms.dtos.PodcastCreateRequestDto;
import com.mediaportal.cms.mappers.EpisodeMapper;
import com.mediaportal.cms.mappers.PodcastMapper;
import com.mediaportal.cms.models.Episode;
import com.mediaportal.cms.models.Podcast;
import com.mediaportal.cms.repositories.PodcastRepository;
import com.mediaportal.cms.services.PodcastService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PodcastServiceTest {

    @Test
    void savesPodcastWithTwoNumberedEpisodes() {
        PodcastRepository repository = mock(PodcastRepository.class);
        EpisodeMapper episodeMapper = new EpisodeMapper();
        PodcastService service = new PodcastService(
                repository, new PodcastMapper(episodeMapper), episodeMapper);

        when(repository.save(any(Podcast.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PodcastCreateRequestDto dto = new PodcastCreateRequestDto();
        dto.setHeader("Бэкенд для начинающих");
        dto.setEpisodes(List.of(
                episode("Первый выпуск", "https://example.com/audio/01.mp3"),
                episode("Второй выпуск", "https://example.com/audio/02.mp3")));

        service.create(dto);

        ArgumentCaptor<Podcast> captor = ArgumentCaptor.forClass(Podcast.class);
        verify(repository).save(captor.capture());
        Podcast saved = captor.getValue();

        assertEquals("Бэкенд для начинающих", saved.getHeader());
        assertEquals(2, saved.getEpisodes().size());

        Episode first = saved.getEpisodes().get(0);
        Episode second = saved.getEpisodes().get(1);
        assertEquals(1, first.getNumber());
        assertEquals(2, second.getNumber());
        assertSame(saved, first.getPodcast());
        assertSame(saved, second.getPodcast());
    }

    private EpisodeRequestDto episode(String header, String url) {
        EpisodeRequestDto dto = new EpisodeRequestDto();
        dto.setHeader(header);
        dto.setUrl(url);
        dto.setDuration(Duration.ofMinutes(12));
        return dto;
    }
}