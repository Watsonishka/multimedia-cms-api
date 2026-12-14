package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.PodcastCreateRequestDto;
import com.mediaportal.cms.dtos.PodcastRequestDto;
import com.mediaportal.cms.dtos.PodcastResponseDto;
import com.mediaportal.cms.models.Podcast;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PodcastMapper {

    private final EpisodeMapper episodeMapper;

    public Podcast toEntity(PodcastCreateRequestDto dto) {
        Podcast podcast = new Podcast();
        podcast.setHeader(dto.getHeader());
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
