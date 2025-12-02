package ru.yandex.practicum.repository;

import org.springframework.lang.NonNull;
import ru.yandex.practicum.model.CommentEntity;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    CommentEntity save(@NonNull CommentEntity comment);

    List<CommentEntity> findAllByPostId(@NonNull Long postId);

    Optional<CommentEntity> findByPostIdAndCommentId(@NonNull Long postId, @NonNull Long commentId);

    Optional<CommentEntity> update(@NonNull CommentEntity comment);

    int deleteByPostIdAndCommentId(@NonNull Long postId, @NonNull Long commentId);

    int countPostCommentsTotal(@NonNull Long postId);
}
