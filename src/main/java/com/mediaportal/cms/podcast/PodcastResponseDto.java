package com.mediaportal.cms.podcast;

import com.mediaportal.cms.episode.EpisodeResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PodcastResponseDto {

    private UUID id;

    private String header;

    private List<EpisodeResponseDto> episodes = new ArrayList<>();
}
