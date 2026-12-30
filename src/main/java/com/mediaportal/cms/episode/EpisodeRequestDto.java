package com.mediaportal.cms.episode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import com.mediaportal.cms.validation.MediaValidation;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Getter
@Setter
public class EpisodeRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank(message = "Заголовок не может быть пустым")
    private String header;

    @NotBlank(message = "URL не может быть пустой")
    @Pattern(regexp = MediaValidation.URL_PATTERN, message = MediaValidation.URL_MESSAGE)
    private String url;

    @NotNull(message = "Длительность должна быть указана")
    @DurationMin(seconds = 1, message = "Длительность должна быть не меньше одной секунды")
    @DurationMax(seconds = MediaValidation.MAX_DURATION_SECONDS, nanos = MediaValidation.MAX_DURATION_NANOS,
            message = MediaValidation.MAX_DURATION_MESSAGE)
    private Duration duration;

    public void setUrl(String url) {
        this.url = url == null ? null : url.strip();
    }
}
