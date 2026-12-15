package com.mediaportal.cms.controllers;

import com.mediaportal.cms.dtos.EpisodeRequestDto;
import com.mediaportal.cms.dtos.EpisodeResponseDto;
import com.mediaportal.cms.services.EpisodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@RequiredArgsConstructor
public class EpisodeController {

    private final EpisodeService episodeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EpisodeResponseDto create(@PathVariable UUID podcastId,
                                     @Valid @RequestBody EpisodeRequestDto dto) {
        return episodeService.create(podcastId, dto);
    }

    @GetMapping
    public List<EpisodeResponseDto> getAll(@PathVariable UUID podcastId) {
        return episodeService.getAllByPodcastId(podcastId);
    }

    @GetMapping("/{id}")
    public EpisodeResponseDto getById(@PathVariable UUID podcastId, @PathVariable UUID id ) {
        return episodeService.getById(podcastId, id);
    }

    @PutMapping("/{id}")
    public EpisodeResponseDto update(@PathVariable UUID podcastId,
                                     @PathVariable UUID id,
                                     @Valid @RequestBody EpisodeRequestDto dto) {
        return episodeService.update(podcastId, id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID podcastId, @PathVariable UUID id) {
        episodeService.delete(podcastId, id);
    }
}
