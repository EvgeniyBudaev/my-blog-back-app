package ru.yandex.practicum.controller.dto.post.response;

import lombok.Builder;

import java.util.List;

@Builder
public record PostListResponseDto(List<PostResponseDto> posts, Boolean hasNext, Boolean hasPrev, Integer lastPage) {
}