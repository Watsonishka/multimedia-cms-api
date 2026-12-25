package com.mediaportal.cms.podcast;

import com.mediaportal.cms.episode.EpisodeRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PodcastCreateRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank(message = "Заголовок не может быть пустым")
    private String header;

    @NotEmpty(message = "Добавьте хотя бы один эпизод")
    private List<@NotNull(message = "Эпизод не может быть null")
        @Valid EpisodeRequestDto> episodes;
}
