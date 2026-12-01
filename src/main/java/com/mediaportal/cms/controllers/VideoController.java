package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.VideoRequestDto;
import com.mediaportal.cms.dtos.VideoResponseDto;
import com.mediaportal.cms.services.VideoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VideoResponseDto create(@Valid @RequestBody VideoRequestDto dto) {
        return videoService.create(dto);
    }

    @GetMapping
    public List<VideoResponseDto> getAll() {
        return videoService.getAll();
    }

    @GetMapping("/{id}")
    public VideoResponseDto getById(@PathVariable UUID id) {
        return videoService.getById(id);
    }

    @PutMapping("/{id}")
    public VideoResponseDto update(@PathVariable UUID id,
                                     @Valid @RequestBody VideoRequestDto dto) {
        return videoService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        videoService.delete(id);
    }
}
