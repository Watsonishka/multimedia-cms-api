package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.VideoRequestDto;
import com.mediaportal.cms.dtos.VideoResponseDto;
import com.mediaportal.cms.models.Video;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    public Video toEntity(VideoRequestDto dto) {
        Video video = new Video();
        updateEntity(video, dto);
        return video;
    }

    public void updateEntity(Video existing, VideoRequestDto dto) {
        existing.setHeader(dto.getHeader());
        existing.setURL(dto.getURL());
        existing.setDuration(dto.getDuration());
    }

    public VideoResponseDto toResponseDto(Video video) {
        return new VideoResponseDto(
                video.getId(),
                video.getHeader(),
                video.getURL(),
                video.getDuration()
        );
    }
}
