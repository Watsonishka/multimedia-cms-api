package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.EpisodeRequestDto;
import com.mediaportal.cms.dtos.EpisodeResponseDto;
import com.mediaportal.cms.models.Episode;
import org.springframework.stereotype.Component;

@Component
public class EpisodeMapper {

    public Episode toEntity(EpisodeRequestDto dto) {
        Episode episode = new Episode();
        updateEntity(episode, dto);
        return episode;
    }

    public void updateEntity(Episode existing, EpisodeRequestDto dto) {
        existing.setHeader(dto.getHeader());
        existing.setURL(dto.getURL());
        existing.setDuration(dto.getDuration());
    }

    public EpisodeResponseDto toResponseDto(Episode episode) {
        return new EpisodeResponseDto(
                episode.getId(),
                episode.getNumber(),
                episode.getHeader(),
                episode.getURL(),
                episode.getDuration(),
                episode.getPodcast() != null ? episode.getPodcast().getId() : null
        );
    }
}
