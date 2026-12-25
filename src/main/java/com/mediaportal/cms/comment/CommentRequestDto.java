package com.mediaportal.cms.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequestDto(

        @NotBlank(message = "Укажите автора комментария")
        @Size(max = 100, message = "Имя автора должно содержать не более 100 символов")
        String author,

        @NotBlank(message = "Введите текст комментария")
        @Size(max = 1000, message = "Комментарий должен содержать не более 1000 символов")
        String text
) {
}