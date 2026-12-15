package com.mediaportal.cms;

import com.mediaportal.cms.dtos.VideoRequestDto;
import com.mediaportal.cms.dtos.VideoResponseDto;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;
import com.mediaportal.cms.mappers.VideoMapper;
import com.mediaportal.cms.models.Video;
import com.mediaportal.cms.repositories.VideoRepository;
import com.mediaportal.cms.services.VideoService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VideoServiceTest {

    private final VideoRepository repository = mock(VideoRepository.class);
    private final VideoService service = new VideoService(repository, new VideoMapper());

    @Test
    void savesUpdatedVideoWithSameId() {
        UUID id = UUID.randomUUID();
        Video video = new Video();
        video.setId(id);
        video.setHeader("Старое название");
        video.setURL("https://example.com/videos/old.mp4");
        video.setDuration(Duration.ofMinutes(5));

        when(repository.findById(id)).thenReturn(Optional.of(video));
        when(repository.save(any(Video.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VideoRequestDto dto = updateRequest();

        VideoResponseDto response = service.update(id, dto);

        ArgumentCaptor<Video> captor = ArgumentCaptor.forClass(Video.class);
        verify(repository).save(captor.capture());
        Video saved = captor.getValue();
        assertEquals(id, saved.getId());
        assertEquals(dto.getHeader(), saved.getHeader());
        assertEquals(dto.getUrl(), saved.getURL());
        assertEquals(dto.getDuration(), saved.getDuration());
        assertEquals(id, response.getId());
    }

    @Test
    void doesNotSaveVideoWhenItIsMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(id, updateRequest()));

        verify(repository, never()).save(any(Video.class));
    }

    private VideoRequestDto updateRequest() {
        VideoRequestDto dto = new VideoRequestDto();
        dto.setHeader("Миграции Flyway на практике");
        dto.setUrl("https://example.com/videos/flyway.mp4");
        dto.setDuration(Duration.ofMinutes(8));
        return dto;
    }
}
