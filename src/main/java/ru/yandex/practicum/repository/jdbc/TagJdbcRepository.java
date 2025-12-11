package ru.yandex.practicum.repository.jdbc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.model.TagEntity;
import ru.yandex.practicum.repository.TagRepository;
import ru.yandex.practicum.repository.jdbc.util.DbUtil;
import ru.yandex.practicum.repository.mapper.TagEntityRowMapper;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Repository
public class TagJdbcRepository implements TagRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<TagEntity> createPostTags(@NonNull Long postId, @NonNull List<String> tags) {
        log.debug("TagJdbcRepository::addPostTags post.id = {}, tags = {} in", postId, tags);
        List<TagEntity> addedTagEntities = List.of();
        if (!tags.isEmpty()) {
            var tagsToBeAddedTextArray = DbUtil.convertToNativePostgreSqlTextArray(jdbcTemplate, tags);
            var sql = """
                        WITH given_tags(t_title) AS (SELECT UNNEST(?::text[])),
                        inserted_tags AS (
                            INSERT INTO tags (title)
                                SELECT t_title
                                FROM given_tags
                                ON CONFLICT (title) DO NOTHING
                                RETURNING id, title
                        ),
                        all_tags AS (
                            SELECT id, title
                            FROM inserted_tags
                            UNION
                            SELECT t.id, t.title
                            FROM tags t
                                JOIN given_tags gt ON t.title = gt.t_title
                        ),
                        linked_tags AS (
                            INSERT INTO post_tag (post_id, tag_id)
                                SELECT ?, id FROM all_tags
                                ON CONFLICT (post_id, tag_id) DO NOTHING
                                RETURNING tag_id
                        )
                    SELECT at.id, at.title
                    FROM all_tags at
                    WHERE at.id IN (SELECT tag_id FROM linked_tags)
                    ORDER BY at.title;
                    """;
            addedTagEntities = jdbcTemplate.query(sql, new TagEntityRowMapper(), tagsToBeAddedTextArray, postId);
        }
        log.debug("TagJdbcRepository::addPostTags post.id = {}, tags = {} out", postId, addedTagEntities);
        return addedTagEntities;
    }

    @Override
    public List<TagEntity> findAllByPostId(@NonNull Long postId) {
        log.debug("TagJdbcRepository::addPostTags {} in", postId);
        var sql = """
                SELECT t.id, t.title
                FROM tags t
                    LEFT JOIN post_tag pt ON t.id = pt.tag_id
                WHERE pt.post_id = ?
                """;
        var tagEntities = jdbcTemplate.query(sql, new TagEntityRowMapper(), postId);
        log.debug("TagJdbcRepository::addPostTags {} out. Result: {}", postId, tagEntities);
        return tagEntities;
    }

    @Override
    public void unlinkAllTagsFromPost(Long postId) {
        log.debug("TagJdbcRepository::unlinkAllTagsFromPost {} in", postId);
        var sql = "DELETE FROM post_tag WHERE post_id = ?";
        jdbcTemplate.update(sql, postId);
        log.debug("TagJdbcRepository::addPostTags {} unlinkAllTagsFromPost out", postId);
    }
}
