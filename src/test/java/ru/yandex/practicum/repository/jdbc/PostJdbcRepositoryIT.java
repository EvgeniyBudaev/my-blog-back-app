package ru.yandex.practicum.repository.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.yandex.practicum.model.PostEntity;
import ru.yandex.practicum.repository.PostRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Integration tests for PostJdbcJdbcRepository")
class PostJdbcRepositoryIT extends AbstractJdbcRepositoryIT {

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM post_tag");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void findAll_emptyResult_noExceptionThrown() {
        var actualResult = postRepository.findAll("", List.of(), 0, 100);
        assertNotNull(actualResult);
        assertNotNull(actualResult.getContent());
        assertTrue(actualResult.getContent().isEmpty());
    }

    @Test
    void findById_emptyResult_noExceptionThrown() {
        var actualResult = postRepository.findById(Long.MIN_VALUE);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void update_nonExistentPost_noExceptionThrown() {
        var nonExistentPost = PostEntity.builder().id(999L).title("Title").text("Text").build();
        var actualResult = postRepository.update(nonExistentPost);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void incrementLikesCountById_nonExistentPost_noExceptionThrown() {
        var actualResult = postRepository.incrementLikesCountById(999L);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void deleteById_nonExistentPost_noExceptionThrown() {
        int deletedRows = postRepository.deleteById(999L);
        assertEquals(0, deletedRows);
    }

    @Test
    void save_success_updatesPostAndReturnAllRequiredFields() {
        var toBeSaved = PostEntity.builder().title("Сказка. Глава 1").text("В некотором Царстве, в некотором Государстве..").build();

        var actualResult = postRepository.save(toBeSaved);

        assertNotNull(actualResult);
        assertAll(
                () -> assertEquals(1L, actualResult.getId()),
                () -> assertEquals(toBeSaved.getTitle(), actualResult.getTitle()),
                () -> assertEquals(toBeSaved.getText(), actualResult.getText()),
                () -> assertEquals(0, actualResult.getLikesCount())
        );
    }

    @Test
    void update_successfulUpdate_returnAllRequiredFields() {
        insertSinglePost();

        var newTitle = "Обновлённый заголовок";
        var newText = "Обновлённый текст";

        var postEntity = PostEntity.builder().id(1L).title(newTitle).text(newText).build();
        var updatedPostOpt = postRepository.update(postEntity);
        var updatedPost = updatedPostOpt.orElseThrow();
        var postFromDb = postRepository.findById(1L).orElseThrow();

        assertAll(
                () -> assertEquals(1L, updatedPost.getId()),
                () -> assertEquals(newTitle, updatedPost.getTitle()),
                () -> assertEquals(newText, updatedPost.getText()),
                () -> assertEquals(0, updatedPost.getLikesCount())
        );

        assertEquals(updatedPost, postFromDb);
    }

    @Test
    void incrementLikesCountById_success_incrementsLikeAndReturnLatestState() {
        insertSinglePost();

        var before = postRepository.findById(1L).orElseThrow();
        int newLikes = postRepository.incrementLikesCountById(1L).orElseThrow();
        var after = postRepository.findById(1L).orElseThrow();

        assertEquals(before.getLikesCount() + 1, newLikes);
        assertEquals(newLikes, after.getLikesCount());
        assertEquals(before.getId(), after.getId());
        assertEquals(before.getTitle(), after.getTitle());
        assertEquals(before.getText(), after.getText());
    }

    @Test
    void deleteById_success_existentPostDeletedFromDb() {
        insertSinglePost();

        int deletedRows = postRepository.deleteById(1L);

        assertEquals(1, deletedRows);
        assertTrue(postRepository.findById(1L).isEmpty());
    }

    private void insertSinglePost() {
        jdbcTemplate.update("""
            INSERT INTO posts (id, title, text, likes_count, comments_count)
            VALUES (1, 'Тестовый заголовок', 'Тестовый текст поста.', 0, 0)
        """);
    }
}