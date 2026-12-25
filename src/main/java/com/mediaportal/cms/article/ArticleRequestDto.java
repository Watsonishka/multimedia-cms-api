package com.mediaportal.cms.article;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ArticleRequestDto {

    @Size(min = 3, max = 150, message = "Размер заголовка должен быть от {min} до {max} символов!")
    @NotBlank (message = "Заголовок не может быть пустым")
    private String header;

    @NotBlank (message = "Описание статьи не может быть пустым")
    @Size(min = 3, max = 1000, message = "Описание статьи должно быть от {min} до {max} символов!")
    private String text;

    @NotEmpty(message = "У статьи должен быть хотя бы один автор")
    private Set<
            @NotBlank(message = "Имя автора не может быть пустым")
            @Size(min = 3, max = 150, message = "Имя автора должно быть от {min} до {max} символов!")
                    String> authors;
}
