package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.PodcastCreateRequestDto;
import com.mediaportal.cms.dtos.PodcastRequestDto;
import com.mediaportal.cms.dtos.PodcastResponseDto;
import com.mediaportal.cms.services.PodcastService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/podcasts")
@RequiredArgsConstructor
public class PodcastController {

    private final PodcastService podcastService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponseDto create(@Valid @RequestBody PodcastCreateRequestDto dto) {return podcastService.create(dto);}

    @GetMapping
    public List<PodcastResponseDto> getAll() {
        return podcastService.getAll();
    }

    @GetMapping("/{id}")
    public PodcastResponseDto getById(@PathVariable UUID id) {
        return podcastService.getById(id);
    }

    @PutMapping("/{id}")
    public PodcastResponseDto update(@PathVariable UUID id,
                                     @Valid @RequestBody PodcastRequestDto dto) {
        return podcastService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        podcastService.delete(id);
    }
}
