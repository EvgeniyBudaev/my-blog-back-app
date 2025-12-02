package ru.yandex.practicum.repository.jdbc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.model.CommentEntity;
import ru.yandex.practicum.repository.mapper.CommentEntityRowMapper;
import ru.yandex.practicum.repository.CommentRepository;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Repository
public class CommentJdbcRepository implements CommentRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public CommentEntity save(@NonNull CommentEntity comment) {
        log.debug("CommentJdbcRepository::save {} in", comment);
        var sql = """
                INSERT INTO comments (post_id, text)
                VALUES (?, ?)
                RETURNING id, post_id, text
                """;
        var saved = jdbcTemplate.queryForObject(sql, new CommentEntityRowMapper(), comment.getText(), comment.getPostId());
        log.debug("CommentJdbcRepository::save {} out", saved);
        return saved;
    }

    @Override
    public List<CommentEntity> findAllByPostId(@NonNull Long postId) {
        log.debug("CommentJdbcRepository::findAllByPostId {} in", postId);
        var sql = """
                SELECT id, post_id, text
                FROM comments
                WHERE post_id = ?
                ORDER BY id
                """;
        var fromDb = jdbcTemplate.query(sql, new CommentEntityRowMapper(), postId);
        log.debug("CommentJdbcRepository::findAllByPostId {} out. Result: {}", postId, fromDb);
        return fromDb;
    }

    @Override
    public Optional<CommentEntity> findByPostIdAndCommentId(@NonNull Long postId, @NonNull Long commentId) {
        log.debug("CommentJdbcRepository::findByPostIdAndCommentId post.id = {}, comment.id = {} in", postId, commentId);
        var sql = """
                SELECT id, post_id, text
                FROM comments
                WHERE post_id = ? AND id = ?
                """;
        CommentEntity fromDb;
        try {
            fromDb = jdbcTemplate.queryForObject(sql, new CommentEntityRowMapper(), postId, commentId);
        } catch (EmptyResultDataAccessException exc) {
            fromDb = null;
        }
        log.debug("CommentJdbcRepository::findByPostIdAndCommentId post.id = {}, comment.id = {} out. Result: {}",
                postId, commentId, fromDb);
        return Optional.ofNullable(fromDb);
    }

    @Override
    public Optional<CommentEntity> update(@NonNull CommentEntity comment) {
        log.debug("CommentJdbcRepository::update {} in", comment);
        var sql = """
                UPDATE comments
                SET text = ?
                WHERE id = ? AND post_id = ?
                RETURNING id, post_id, text
                """;
        CommentEntity updated;
        try {
            updated = jdbcTemplate.queryForObject(
                    sql, new CommentEntityRowMapper(), comment.getText(), comment.getId(), comment.getPostId()
            );
        } catch (EmptyResultDataAccessException exc) {
            updated = null;
        }
        log.debug("CommentJdbcRepository::update {} out", updated);
        return Optional.ofNullable(updated);
    }

    @Override
    public int deleteByPostIdAndCommentId(@NonNull Long postId, @NonNull Long commentId) {
        log.debug("CommentJdbcRepository::deleteByPostIdAndCommentId post.id = {}, comment.id = {} in", postId, commentId);
        var sql = "DELETE FROM comments WHERE id = ? AND post_id = ?";
        var deletedTotal = jdbcTemplate.update(sql, commentId, postId);
        log.debug("CommentJdbcRepository::deleteByPostIdAndCommentId post.id = {}, comment.id = {} out. Number of deleted rows: {}",
                postId, commentId, deletedTotal);
        return deletedTotal;
    }

    @Override
    public int countPostCommentsTotal(@NonNull Long postId) {
        log.debug("CommentJdbcRepository::countPostCommentsTotal {} in", postId);
        var sql = "SELECT COUNT(id) FROM comments WHERE post_id = ?";
        var totalCommentsNumber = jdbcTemplate.queryForObject(sql, Integer.class, postId);
        log.debug("CommentJdbcRepository::countPostCommentsTotal {} out. Result: {}", postId, totalCommentsNumber);
        return totalCommentsNumber != null ? totalCommentsNumber : 0;
    }
}
