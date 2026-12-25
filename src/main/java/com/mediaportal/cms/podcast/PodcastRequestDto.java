package com.mediaportal.cms.podcast;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PodcastRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank(message = "Заголовок не может быть пустым")
    private String header;
}
