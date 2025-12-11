package ru.yandex.practicum.controller.dto.post.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostUpdateRequestDto(@NotNull(message = "PostUpdateRequestDto.id is required")
                                   Long id,

                                   @NotNull(message = "PostUpdateRequestDto.title is required")
                                   @Size(max = 255, message = "PostUpdateRequestDto.title max length = 255")
                                   String title,

                                   @NotNull(message = "PostUpdateRequestDto.text is required")
                                   String text,

                                   @NotNull(message = "PostUpdateRequestDto.tags is required")
                                   List<String> tags) {
}

