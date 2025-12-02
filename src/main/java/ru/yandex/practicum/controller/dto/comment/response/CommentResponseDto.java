package ru.yandex.practicum.controller.dto.comment.response;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CommentResponseDto(@NotNull(message = "CommentResponseDto.id is required")
                                 Long id,

                                 @NotNull(message = "CommentResponseDto.text is required")
                                 String text,

                                 @NotNull(message = "CommentResponseDto.postId is required")
                                 Long postId) {
}
