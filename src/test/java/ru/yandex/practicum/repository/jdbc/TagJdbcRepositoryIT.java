package ru.yandex.practicum.repository.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.yandex.practicum.model.TagEntity;
import ru.yandex.practicum.repository.TagRepository;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Integration tests for TagJdbcRepository")
class TagJdbcRepositoryIT extends AbstractJdbcRepositoryIT {

    @Autowired
    private TagRepository tagRepository;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM post_tag");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void createPostTags_emptyTagsList_noTagsCreated() {
        var emptyTagsList = List.<String>of();
        var actualResult = tagRepository.createPostTags(1L, emptyTagsList);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void findAllByPostId_emptyResult_noExceptionThrown() {
        var actualResult = tagRepository.findAllByPostId(1L);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void findAllByPostId_nonExistentPost_returnsEmptyList() {
        var actualResult = tagRepository.findAllByPostId(Long.MIN_VALUE);
        assertNotNull(actualResult);
        assertTrue(actualResult.isEmpty());
    }

    @Test
    void createPostTags_newTags_successfullyCreatedAndLinked() {
        insertPost(1L, "Пост без тегов", "Текст поста.");

        var tagsToBeSaved = List.of("t1", "t2", "t3");
        var actualResult = tagRepository.createPostTags(1L, tagsToBeSaved);

        assertNotNull(actualResult);
        assertEquals(3, actualResult.size());
        actualResult.forEach(tag -> {
            assertNotNull(tag.getId());
            assertTrue(tagsToBeSaved.contains(tag.getTitle()));
        });

        var linkedTags = tagRepository.findAllByPostId(1L);
        assertEquals(3, linkedTags.size());
        assertTrue(linkedTags.stream().map(TagEntity::getTitle).collect(Collectors.toSet())
                .containsAll(tagsToBeSaved));
    }

    @Test
    void createPostTags_existingTags_successfullyLinkedOnly() {
        insertPost(1L, "Пост", "Текст.");
        insertTags("t1", "t2");

        var tagsToLink = List.of("t1", "t2");
        var actualResult = tagRepository.createPostTags(1L, tagsToLink);

        assertEquals(2, actualResult.size());
        assertTrue(actualResult.stream().map(TagEntity::getTitle).collect(Collectors.toSet())
                .containsAll(tagsToLink));

        assertEquals(2, tagRepository.findAllByPostId(1L).size());
    }

    @Test
    void createPostTags_mixedNewAndExisting_success() {
        insertPost(1L, "Пост", "Текст.");
        insertTags("t1"); // только t1 существует

        var tags = List.of("t1", "t2", "t3");
        var result = tagRepository.createPostTags(1L, tags);

        assertEquals(3, result.size());
        assertTrue(result.stream().map(TagEntity::getTitle).collect(Collectors.toSet())
                .containsAll(tags));

        assertEquals(3, tagRepository.findAllByPostId(1L).size());
    }

    @Test
    void findAllByPostId_withExistingTags_returnsCorrectTags() {
        insertPostWithTags(1L, "Пост с тегами", "Текст.", List.of("t1", "t3"));

        var actualResult = tagRepository.findAllByPostId(1L);

        assertNotNull(actualResult);
        assertEquals(2, actualResult.size());
        var tagNames = actualResult.stream().map(TagEntity::getTitle).collect(Collectors.toSet());
        assertTrue(tagNames.contains("t1"));
        assertTrue(tagNames.contains("t3"));
    }

    @Test
    void unlinkAllTagsFromPost_success_allTagsUnlinked() {
        insertPostWithTags(1L, "Пост", "Текст.", List.of("t1", "t2"));
        assertFalse(tagRepository.findAllByPostId(1L).isEmpty());

        tagRepository.unlinkAllTagsFromPost(1L);
        assertTrue(tagRepository.findAllByPostId(1L).isEmpty());
    }

    private void insertPost(Long id, String title, String text) {
        jdbcTemplate.update(
                "INSERT INTO posts (id, title, text) VALUES (?, ?, ?)",
                id, title, text
        );
    }

    private void insertTags(String... tagTitles) {
        for (String title : tagTitles) {
            jdbcTemplate.update("INSERT INTO tags (title) VALUES (?) ON CONFLICT DO NOTHING", title);
        }
    }

    private void insertPostWithTags(Long postId, String title, String text, List<String> tagNames) {
        insertPost(postId, title, text);
        insertTags(tagNames.toArray(new String[0]));

        for (String tagName : tagNames) {
            Long tagId = jdbcTemplate.queryForObject(
                    "SELECT id FROM tags WHERE title = ?", Long.class, tagName
            );
            jdbcTemplate.update(
                    "INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                    postId, tagId
            );
        }
    }
}