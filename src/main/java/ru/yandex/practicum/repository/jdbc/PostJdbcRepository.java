package ru.yandex.practicum.repository.jdbc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.model.PostEntityPage;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.repository.jdbc.util.DbUtil;
import ru.yandex.practicum.repository.mapper.PostEntityRowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
@RequiredArgsConstructor
public class PostJdbcRepository implements PostRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public PostEntity save(@NonNull PostEntity post) {
        log.debug("PostJdbcRepository::save {} in", post);
        var sql = """
            INSERT INTO posts (title, text)
            VALUES (?, ?)
            RETURNING id p_id, title p_title, text p_text, likes_count p_likes
        """;
        var saved = jdbcTemplate.queryForObject(sql, new PostEntityRowMapper(), post.getTitle(), post.getText());
        log.debug("PostJdbcRepository::save {} out", saved);
        return saved;
    }

    @Override
    public PostEntityPage findAll(@NonNull String textFilter, @NonNull List<String> tagsFilter, int offset, int limit) {
        log.debug("PostJdbcRepository::findAll textFragment = {}, tagsFilter = {}, offset = {}, limit = {} in",
                textFilter, tagsFilter, offset, limit);
        var textAndTitleSearchPattern = "%" + textFilter + "%";
        var requiredTags = DbUtil.convertToNativePostgreSqlTextArray(jdbcTemplate, tagsFilter);
        var sql = """
                    WITH post_ids_filtered_by_text_and_title AS (
                        SELECT id
                        FROM posts
                        WHERE title ILIKE ? OR text ILIKE ?
                    ),
                    tags_filter AS (
                        SELECT id, title
                        FROM tags
                        WHERE ? OR title = ANY(?::text[])
                    ),
                    post_ids_filtered_by_tags AS (
                        SELECT pt.post_id
                        FROM post_tag pt
                            JOIN tags_filter tf ON pt.tag_id = tf.id
                        GROUP BY pt.post_id
                        HAVING ? OR COUNT(DISTINCT pt.tag_id) = ?
                    ),
                    filtered_posts AS (
                        SELECT pifbtat.id
                        FROM post_ids_filtered_by_text_and_title pifbtat
                        WHERE ? OR pifbtat.id IN (
                            SELECT pifbt.post_id FROM post_ids_filtered_by_tags pifbt
                        )
                    )
                -- main query
                SELECT p.id AS p_id,
                       p.title AS p_title,
                       p.text AS p_text,
                       p.likes_count AS p_likes,
                       COUNT(p.id) OVER() AS p_total_count,
                       COUNT(DISTINCT c.id) AS p_total_comments,
                       COALESCE(
                            JSON_AGG(
                                JSON_BUILD_OBJECT(
                                    'id', t.id,
                                    'title', t.title
                                )
                            ) FILTER (WHERE t.id IS NOT NULL),
                            '[]'::json
                       ) AS p_tags_json_array
                FROM posts p
                    JOIN filtered_posts fp ON p.id = fp.id
                    LEFT JOIN comments c ON p.id = c.post_id
                    LEFT JOIN post_tag pt ON p.id = pt.post_id
                    LEFT JOIN tags t ON pt.tag_id = t.id
                GROUP BY p.id, p.title, p.text, p.likes_count
                OFFSET ?
                LIMIT ?
                """;
        var page = jdbcTemplate.query(
                sql,
                new PostEntityPageExtractor(),
                textAndTitleSearchPattern,
                textAndTitleSearchPattern,
                tagsFilter.isEmpty(),
                requiredTags,
                tagsFilter.isEmpty(),
                tagsFilter.size(),
                tagsFilter.isEmpty(),
                offset,
                limit
        );
        if (page == null) {
            page = new PostEntityPage();
        }
        page.setCurrentPageNumber(offset);
        page.setCurrentPageSize(limit);
        log.debug("PostJdbcRepository::findAll textFragment = {}, tagsFilter = {}, offset = {}, limit = {} out. Result: {}",
                textFilter, tagsFilter, offset, limit, page);
        return page;
    }

    @Override
    public Optional<PostEntity> findById(@NonNull Long postId) {
        log.debug("PostJdbcRepository::findById {} in", postId);
        var sql = """
                SELECT p.id AS p_id,
                       p.title AS p_title,
                       p.text AS p_text,
                       p.likes_count AS p_likes,
                       COUNT(p.id) OVER() AS p_total_count,
                       COUNT(c.id) AS p_total_comments
                FROM posts p
                    LEFT JOIN comments c ON p.id = c.post_id
                WHERE p.id = ?
                GROUP BY p.id, p.title, p.text, p.likes_count
                ORDER BY p.id
                """;
        PostEntity fromDb;
        try {
            fromDb = jdbcTemplate.queryForObject(sql, new PostEntityRowMapper(), postId);
        } catch (EmptyResultDataAccessException exc) {
            fromDb = null;
        }
        log.debug("PostJdbcRepository::findById {} out. Result: {}", postId, fromDb);
        return Optional.ofNullable(fromDb);
    }

    @Override
    public Optional<PostEntity> update(@NonNull PostEntity post) {
        log.debug("PostJdbcRepository::update {} in", post);
        var sql = """
                UPDATE posts
                SET title = ?, text = ?
                WHERE id = ?
                RETURNING id p_id, title p_title, text p_text, likes_count p_likes
                """;
        PostEntity updated;
        try {
            updated = jdbcTemplate.queryForObject(
                    sql, new PostEntityRowMapper(), post.getTitle(), post.getText(), post.getId()
            );
        } catch (EmptyResultDataAccessException exc) {
            updated = null;
        }
        log.debug("PostJdbcRepository::update {} out", updated);
        return Optional.ofNullable(updated);
    }

    @Override
    public int deleteById(@NonNull Long postId) {
        log.debug("PostJdbcRepository::deleteById {} in", postId);
        var sql = "DELETE FROM posts WHERE id = ?";
        var deletedTotal = jdbcTemplate.update(sql, postId);
        log.debug("PostJdbcRepository::deleteById {} out. Number of deleted rows: {}", postId, deletedTotal);
        return deletedTotal;
    }

    @Override
    public Optional<Integer> incrementLikesCountById(@NonNull Long postId) {
        log.debug("PostJdbcRepository::incrementLikesCountById {} in", postId);
        var sql = """
                UPDATE posts
                SET likes_count = likes_count + 1
                WHERE id = ?
                RETURNING likes_count
                """;
        Integer likesTotal;
        try {
            likesTotal = jdbcTemplate.queryForObject(sql, Integer.class, postId);
        } catch (EmptyResultDataAccessException exc) {
            likesTotal = null;
        }
        log.debug("PostJdbcRepository::incrementLikesCountById {} out. Result: {}", postId, likesTotal);
        return Optional.ofNullable(likesTotal);
    }

    @Override
    public boolean isExistById(@NonNull Long postId) {
        log.debug("PostJdbcRepository::isExistById {} in", postId);
        var sql = "SELECT EXISTS(SELECT 1 FROM posts WHERE id = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, postId);
        log.debug("PostJdbcRepository::isExistById {} out. Result: {}", postId, Boolean.TRUE.equals(exists));
        return Boolean.TRUE.equals(exists);
    }

    private static class PostEntityPageExtractor implements ResultSetExtractor<PostEntityPage> {
        @Override
        public PostEntityPage extractData(@NonNull ResultSet rs) throws SQLException, DataAccessException {
            log.debug("PostEntityRowMapper::mapRow ResultSet = {} in", rs);
            var postEntities = new ArrayList<PostEntity>();
            int totalCount = 0;
            while (rs.next()) {
                var postEntity = PostEntity.builder()
                        .id(rs.getLong("p_id"))
                        .title(rs.getString("p_title"))
                        .text(rs.getString("p_text"))
                        .likesCount(rs.getInt("p_likes"))
                        .commentsCount(rs.getInt("p_total_comments"))
                        .tags(new ArrayList<>(DbUtil.getTags(rs)))
                        .build();
                if (totalCount == 0) {
                    totalCount = rs.getInt("p_total_count");
                }
                postEntities.add(postEntity);
            }
            var postEntityPage = new PostEntityPage(postEntities, totalCount);
            log.debug("PostEntityRowMapper::mapRow ResultSet = {} out. Result: {}", rs, postEntityPage);
            return postEntityPage;
        }
    }
}
