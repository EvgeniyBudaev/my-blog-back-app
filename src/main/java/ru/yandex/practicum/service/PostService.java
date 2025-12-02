package ru.yandex.practicum.service;

import org.springframework.lang.NonNull;
import ru.yandex.practicum.controller.dto.post.request.PostCreateRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostListGetRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;
import ru.yandex.practicum.controller.dto.post.response.PostListResponseDto;
import ru.yandex.practicum.controller.dto.post.response.PostResponseDto;

public interface PostService {
    PostResponseDto create(@NonNull PostCreateRequestDto dto);

    PostListResponseDto findAll(@NonNull PostListGetRequestDto dto);

    PostResponseDto findOne(@NonNull Long postId);

    PostResponseDto update(@NonNull Long postId, @NonNull PostUpdateRequestDto dto);

    void delete(@NonNull Long postId);

    Integer addLike(@NonNull Long postId);
}
