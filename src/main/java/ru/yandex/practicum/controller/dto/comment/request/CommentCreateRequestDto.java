package ru.yandex.practicum.controller.dto.comment.request;

import jakarta.validation.constraints.NotNull;

public record CommentCreateRequestDto(@NotNull(message = "CommentCreateRequestDto.text is required")
                                      String text,

                                      @NotNull(message = "CommentCreateRequestDto.postId is required")
                                      Long postId) {
}
