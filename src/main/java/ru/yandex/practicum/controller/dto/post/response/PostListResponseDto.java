package ru.yandex.practicum.controller.dto.post.response;

import java.util.List;

public record PostListResponseDto(List<PostResponseDto> posts, Boolean hasNext, Boolean hasPrev, Integer lastPage) {
}