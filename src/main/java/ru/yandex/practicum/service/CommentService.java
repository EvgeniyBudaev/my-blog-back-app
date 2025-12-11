package ru.yandex.practicum.service;

import org.springframework.lang.NonNull;
import ru.yandex.practicum.controller.dto.comment.request.CommentCreateRequestDto;
import ru.yandex.practicum.controller.dto.comment.response.CommentResponseDto;

import java.util.List;

public interface CommentService {
    CommentResponseDto addPostComment(@NonNull Long postId, @NonNull CommentCreateRequestDto dto);

    List<CommentResponseDto> findPostComments(@NonNull Long postId);

    CommentResponseDto findPostComment(@NonNull Long postId, @NonNull Long commentId);

    CommentResponseDto updatePostComment(@NonNull Long postId, @NonNull Long commentId, @NonNull CommentResponseDto dto);

    void deletePostComment(@NonNull Long postId, @NonNull Long commentId);
}
