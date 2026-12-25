package com.mediaportal.cms.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentUpdateRequestDto(

        @NotBlank(message = "Введите текст комментария")
        @Size(max = 1000, message = "Комментарий должен содержать не более 1000 символов")
        String text
) {
}