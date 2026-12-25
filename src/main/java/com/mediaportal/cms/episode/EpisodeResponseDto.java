package com.mediaportal.cms.episode;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EpisodeResponseDto {

    private UUID id;

    private int number;

    private String header;

    private String url;

    private Duration duration;

    private UUID podcastId;
}
