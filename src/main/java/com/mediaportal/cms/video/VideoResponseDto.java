package com.mediaportal.cms.video;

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
public class VideoResponseDto {

    private UUID id;

    private String header;

    private String url;

    private Duration duration;
}
