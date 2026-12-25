package com.mediaportal.cms.episode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Getter
@Setter
public class EpisodeRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank(message = "Заголовок не может быть пустым")
    private String header;

    @NotBlank(message = "URL не может быть пустой")
    @Pattern(
            regexp = "^https?://"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+"
                    + "[A-Za-z]{2,63}"
                    + "(?:/(?:[A-Za-z0-9._~!$&'()*+,;=:@-]|%[0-9A-Fa-f]{2})+)+"
                    + "(?:\\?(?:[A-Za-z0-9._~!$&'()*+,;=:@/?-]|%[0-9A-Fa-f]{2})*)?$",
            message = "Укажите URL с протоколом http или https, доменом и указав путь"
    )
    private String url;

    @NotNull(message = "Длительность должна быть указана")
    @DurationMin(seconds = 1, message = "Длительность видео должна быть больше 0 секунд")
    private Duration duration;

    public void setUrl(String url) {
        this.url = url == null ? null : url.strip();
    }
}
