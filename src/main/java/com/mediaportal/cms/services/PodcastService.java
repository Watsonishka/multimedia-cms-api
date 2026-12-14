package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.EpisodeRequestDto;
import com.mediaportal.cms.dtos.PodcastCreateRequestDto;
import com.mediaportal.cms.dtos.PodcastRequestDto;
import com.mediaportal.cms.dtos.PodcastResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.EpisodeMapper;
import com.mediaportal.cms.mappers.PodcastMapper;
import com.mediaportal.cms.models.Episode;
import com.mediaportal.cms.models.Podcast;
import com.mediaportal.cms.repositories.PodcastRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastMapper podcastMapper;
    private final EpisodeMapper episodeMapper;

    @Transactional
    public PodcastResponseDto create(PodcastCreateRequestDto dto) {
        Podcast podcast = podcastMapper.toEntity(dto);

        int number = 1;
        for (EpisodeRequestDto episodeDto : dto.getEpisodes()) {
            Episode episode = episodeMapper.toEntity(episodeDto);
            episode.setNumber(number);
            addEpisode(podcast, episode);
            number++;
        }

        Podcast savedPodcast = podcastRepository.save(podcast);
        return podcastMapper.toResponseDto(savedPodcast);
    }

    public List<PodcastResponseDto> getAll() {
        return podcastRepository.findAll().stream()
                .map(podcastMapper::toResponseDto)
                .toList();
    }

    public PodcastResponseDto getById(UUID id) {return podcastMapper.toResponseDto(findEntityById(id));}

    public PodcastResponseDto update(UUID id, PodcastRequestDto dto) {
        Podcast existing = findEntityById(id);
        podcastMapper.updateEntity(existing, dto);
        return podcastMapper.toResponseDto(podcastRepository.save(existing));
    }

    public void delete(UUID id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Подкаст не найден: " + id);
        }
        podcastRepository.deleteById(id);
    }

    private Podcast findEntityById(UUID id) {
        return podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст не найден: " + id));
    }

    private void addEpisode(Podcast podcast, Episode episode) {
        episode.setPodcast(podcast);
        podcast.getEpisodes().add(episode);
    }
}