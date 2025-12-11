package ru.yandex.practicum.repository;

import org.springframework.lang.NonNull;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.model.PostEntityPage;

import java.util.List;
import java.util.Optional;

public interface PostRepository {
    PostEntity save(@NonNull PostEntity post);

    PostEntityPage findAll(@NonNull String textFilter, @NonNull List<String> tagsFilter, int offset, int limit);

    Optional<PostEntity> findById(@NonNull Long postId);

    Optional<PostEntity> update(@NonNull PostEntity post);

    int deleteById(@NonNull Long postId);

    Optional<Integer> incrementLikesCountById(@NonNull Long postId);

    boolean isExistById(@NonNull Long postId);
}
