package ru.yandex.practicum.repository;

import org.springframework.lang.NonNull;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.model.TagEntity;

import java.util.List;

public interface TagRepository {
    /**
     * Добавление тегов к посту: несуществующие теги будут предварительно сохранены в БД, существующие останутся неизменными
     * <p>
     * @param postId        идентфиикатор {@link PostEntity}
     * @param tags список наименований тегов ({@link TagEntity#getTitle()}) для привязки к посту
     * @return список уникальных тегов, привязанных к посту с полной информацией по ним
     */
    List<TagEntity> createPostTags(@NonNull Long postId, @NonNull List<String> tags);

    /**
     * Получение всех тегов, привязанных к указанному посту.
     *
     * @param postId идентификатор поста ({@link PostEntity#getId()})
     * @return список тегов ({@link TagEntity}), связанных с постом; возвращает пустой список, если пост не имеет тегов или не существует
     */
    List<TagEntity> findAllByPostId(@NonNull Long postId);

    /**
     * Удалить связь между переданным постом (идентификаитором) и всеми его тегами. Сами теги из БД удалены не будут
     * <p>
     * @param postId идентификатор поста
     */
    void unlinkAllTagsFromPost(Long postId);
}
