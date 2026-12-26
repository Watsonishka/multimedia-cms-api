package com.mediaportal.cms.episode;

import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.podcast.Podcast;
import com.mediaportal.cms.podcast.PodcastRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EpisodeService {

    private static final String UNIQUE_EPISODE_NUMBER = "episodes_podcast_id_number_key";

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

        try {
            return episodeMapper.toResponseDto(episodeRepository.save(episode));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && UNIQUE_EPISODE_NUMBER.equals(violation.getConstraintName())) {
                throw new EpisodeNumberConflictException(nextNumber, exception);
            }
            throw exception;
        }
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
