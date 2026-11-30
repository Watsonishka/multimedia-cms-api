package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.PodcastRequestDto;
import com.mediaportal.cms.dtos.PodcastResponseDto;
import com.mediaportal.cms.models.Podcast;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PodcastMapper {

    private final EpisodeMapper episodeMapper;

    public Podcast toEntity(PodcastRequestDto dto) {
        Podcast podcast = new Podcast();
        updateEntity(podcast, dto);
        return podcast;
    }

    public void updateEntity(Podcast existing, PodcastRequestDto dto) {
        existing.setHeader(dto.getHeader());
    }

    public PodcastResponseDto toResponseDto(Podcast podcast) {
        return new PodcastResponseDto(
                podcast.getId(),
                podcast.getHeader(),
                podcast.getEpisodes().stream().map(episodeMapper::toResponseDto).toList()
        );
    }
}
