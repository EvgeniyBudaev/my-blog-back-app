package ru.yandex.practicum.repository.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import ru.yandex.practicum.model.CommentEntity;
import ru.yandex.practicum.repository.CommentRepository;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Integration tests for CommentJdbcRepository")
public class CommentJdbcRepositoryIT extends AbstractJdbcRepositoryIT {
    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM post_tag");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void findAllByPostId_emptyResult_noExceptionThrown() {
        var actualResult = commentRepository.findAllByPostId(1L);

        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "10, 10",
            "1, 5",
            "5, 1"
    })
    void findById_emptyResult_noExceptionThrown(Long postId, Long commentId) {
        insertSinglePostWithSingleComment();

        var actualResult = commentRepository.findByPostIdAndCommentId(postId, commentId);

        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 12345678",
            "12345678, 1",
            "12345678, 12345678"
    })
    void update_nonExistentPostAndOrComment_dbDataMustNotBeUpdated_and_noExceptionThrown(Long postId, Long commentId) {
        insertSinglePostWithSingleComment();

        String newText = "Обновлённый текст";
        var updatedEntity = CommentEntity.builder().id(commentId).postId(postId).text(newText).build();

        var actualResult = commentRepository.update(updatedEntity);

        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());

        var original = commentRepository.findByPostIdAndCommentId(1L, 1L).orElseThrow();
        assertNotEquals(newText, original.getText());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 12345678",
            "12345678, 1",
            "12345678, 12345678"
    })
    void deleteById_nonExistentPostAndOrComment_dbDataMustNotBeUpdated_and_noExceptionThrown(Long postId, Long commentId) {
        insertSinglePostWithSingleComment();

        int deletedRows = commentRepository.deleteByPostIdAndCommentId(postId, commentId);
        assertEquals(0, deletedRows);
    }

    @Test
    void deleteById_success_existentCommentDeletedFromDb() {
        insertSinglePostWithSingleComment();

        var toBeDeleted = commentRepository.findByPostIdAndCommentId(1L, 1L).orElseThrow();
        int deletedRows = commentRepository.deleteByPostIdAndCommentId(toBeDeleted.getPostId(), toBeDeleted.getId());

        assertEquals(1, deletedRows);
        assertTrue(commentRepository.findByPostIdAndCommentId(toBeDeleted.getPostId(), toBeDeleted.getId()).isEmpty());
    }


    private void insertSinglePostWithSingleComment() {
        jdbcTemplate.update("""
            INSERT INTO posts (id, title, text)
            VALUES (1, 'Тестовый пост', 'Содержимое тестового поста')
        """);

        jdbcTemplate.update("""
            INSERT INTO comments (id, post_id, text)
            VALUES (1, 1, 'Исходный комментарий')
        """);
    }
}
