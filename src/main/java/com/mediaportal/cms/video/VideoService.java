package com.mediaportal.cms.video;

import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;

    public VideoResponseDto create(VideoRequestDto dto) {
        Video video = videoMapper.toEntity(dto);
        return videoMapper.toResponseDto(videoRepository.save(video));
    }

    public List<VideoResponseDto> getAll() {
        return videoRepository.findAll().stream()
                .map(videoMapper::toResponseDto)
                .toList();
    }

    public VideoResponseDto getById(UUID id) {
        return videoMapper.toResponseDto(findEntityById(id));
    }

    public VideoResponseDto update(UUID id, VideoRequestDto dto) {
        Video existing = findEntityById(id);
        videoMapper.updateEntity(existing, dto);
        return videoMapper.toResponseDto(videoRepository.save(existing));
    }

    public void delete(UUID id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Видео не найдено: " + id);
        }
        videoRepository.deleteById(id);
    }

    private Video findEntityById(UUID id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео не найдено: " + id));
    }
}
