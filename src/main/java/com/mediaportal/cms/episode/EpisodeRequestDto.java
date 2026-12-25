package com.mediaportal.cms.episode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.time.DurationMin;
import org.hibernate.validator.constraints.URL;

import java.time.Duration;

@Getter
@Setter
public class EpisodeRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank(message = "Заголовок не может быть пустым")
    private String header;

    @NotBlank(message = "URL не может быть пустой")
    @URL(message = "Некорректный формат URL")
    private String url;

    @NotNull(message = "Длительность должна быть указана")
    @DurationMin(seconds = 1, message = "Длительность видео должна быть больше 0 секунд")
    private Duration duration;
}
