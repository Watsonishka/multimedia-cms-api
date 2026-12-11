package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.PodcastRequestDto;
import com.mediaportal.cms.dtos.PodcastResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.PodcastMapper;
import com.mediaportal.cms.models.Podcast;
import com.mediaportal.cms.repositories.PodcastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastMapper podcastMapper;

    public PodcastResponseDto create(PodcastRequestDto dto) {
        Podcast podcast = podcastMapper.toEntity(dto);
        return podcastMapper.toResponseDto(podcastRepository.save(podcast));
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
}