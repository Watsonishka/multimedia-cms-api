package com.mediaportal.cms.episode;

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
        existing.setURL(dto.getUrl());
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
