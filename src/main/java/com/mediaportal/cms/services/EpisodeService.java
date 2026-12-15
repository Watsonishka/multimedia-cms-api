package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.ArticleResponseDto;
import com.mediaportal.cms.dtos.EpisodeRequestDto;
import com.mediaportal.cms.dtos.EpisodeResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.EpisodeMapper;
import com.mediaportal.cms.models.Episode;
import com.mediaportal.cms.models.Podcast;
import com.mediaportal.cms.repositories.EpisodeRepository;
import com.mediaportal.cms.repositories.PodcastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EpisodeService {

    private final EpisodeRepository episodeRepository;
    private final PodcastRepository podcastRepository;
    private final EpisodeMapper episodeMapper;

    public EpisodeResponseDto create(UUID podcastId, EpisodeRequestDto dto) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст не найден: " + podcastId));

        Episode episode = episodeMapper.toEntity(dto);
        episode.setPodcast(podcast);
        int nextNumber = episodeRepository.findMaxNumberByPodcastId(podcastId) + 1;
        episode.setNumber(nextNumber);

        return episodeMapper.toResponseDto(episodeRepository.save(episode));
    }

    public List<EpisodeResponseDto> getAllByPodcastId(UUID podcastId) {
        return episodeRepository.findByPodcastIdOrderByNumberAsc(podcastId).stream()
                .map(episodeMapper::toResponseDto)
                .toList();
    }

    public EpisodeResponseDto getById(UUID podcastId, UUID id) {
        return episodeMapper.toResponseDto(findEntityById(podcastId,id));
    }

    public EpisodeResponseDto update(UUID podcastId, UUID id, EpisodeRequestDto dto) {
        Episode existing = findEntityById(podcastId, id);
        episodeMapper.updateEntity(existing, dto);
        return episodeMapper.toResponseDto(episodeRepository.save(existing));
    }

    public void delete(UUID podcastId, UUID id) {
        Episode episode = findEntityById(podcastId, id);
        episodeRepository.delete(episode);
    }

    private Episode findEntityById(UUID podcastId, UUID id) {
        Episode episode = episodeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Эпизод не найден: " + id));

        if (!podcastId.equals(episode.getPodcast().getId())) {
            throw new ResourceNotFoundException(
                    "Эпизод " + id + " не найден в подкасте " + podcastId);
        }

        return episode;
    }
}