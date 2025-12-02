package ru.yandex.practicum.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.yandex.practicum.controller.dto.post.request.PostCreateRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostListGetRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;
import ru.yandex.practicum.controller.dto.post.response.PostListResponseDto;
import ru.yandex.practicum.controller.dto.post.response.PostResponseDto;
import ru.yandex.practicum.exception.InconsistentPostDataException;
import ru.yandex.practicum.exception.PostNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("Integration tests for PostService")
public class PostServiceIT extends AbstractJdbcServiceIT {
    @Autowired
    private PostService postService;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM post_tag");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void create_shouldCreatePostWithTags() {
        var dto = new PostCreateRequestDto("My Post", "Hello world!", List.of("java", "spring"));

        PostResponseDto result = postService.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("My Post");
        assertThat(result.getText()).isEqualTo("Hello world!");
        assertThat(result.getLikesCount()).isEqualTo(0);
        assertThat(result.getCommentsCount()).isEqualTo(0);
        assertThat(result.getTags()).containsExactlyInAnyOrder("java", "spring");
        assertThat(result.getId()).isNotNull();

        List<?> posts = jdbcTemplate.queryForList("SELECT * FROM posts WHERE id = ?", result.getId());
        assertThat(posts).hasSize(1);

        List<String> tags = jdbcTemplate.queryForList(
                "SELECT t.name FROM tags t " +
                        "JOIN post_tag pt ON t.id = pt.tag_id " +
                        "WHERE pt.post_id = ?",
                String.class,
                result.getId()
        );
        assertThat(tags).containsExactlyInAnyOrder("java", "spring");
    }

    @Test
    void findOne_shouldReturnPostWithTags_whenExists() {
        insertPost(100L, "Test", "Content", 5, 3);
        insertTag(1L, "tech");
        insertTag(2L, "news");
        linkPostWithTag(100L, 1L);
        linkPostWithTag(100L, 2L);

        PostResponseDto result = postService.findOne(100L);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getTitle()).isEqualTo("Test");
        assertThat(result.getLikesCount()).isEqualTo(5);
        assertThat(result.getCommentsCount()).isEqualTo(3);
        assertThat(result.getTags()).containsExactlyInAnyOrder("tech", "news");
    }

    @Test
    void findOne_shouldThrowPostNotFoundException_whenPostDoesNotExist() {
        assertThatThrownBy(() -> postService.findOne(999L))
                .isInstanceOf(PostNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void update_shouldUpdatePostAndReplaceTags() {
        var created = postService.create(new PostCreateRequestDto("Old", "Old text", List.of("old")));
        Long postId = created.getId();

        jdbcTemplate.update(
                "INSERT INTO comments (post_id, text) VALUES (?, ?)", postId, "A comment"
        );

        var updateDto = new PostUpdateRequestDto(postId, "New Title", "New text", List.of("new", "tag"));
        PostResponseDto updated = postService.update(postId, updateDto);

        assertThat(updated.getTitle()).isEqualTo("New Title");
        assertThat(updated.getText()).isEqualTo("New text");
        assertThat(updated.getTags()).containsExactlyInAnyOrder("new", "tag");
        assertThat(updated.getCommentsCount()).isEqualTo(1);

        List<String> tagsInDb = jdbcTemplate.queryForList(
                "SELECT t.name FROM tags t " +
                        "JOIN post_tag pt ON t.id = pt.tag_id " +
                        "WHERE pt.post_id = ?",
                String.class,
                postId
        );
        assertThat(tagsInDb).containsExactlyInAnyOrder("new", "tag");
    }

    @Test
    void update_shouldThrowInconsistentPostDataException_whenIdMismatch() {
        var dto = new PostUpdateRequestDto(200L, "Title", "Text", List.of());

        assertThatThrownBy(() -> postService.update(100L, dto))
                .isInstanceOf(InconsistentPostDataException.class)
                .hasMessage("Request path post.id != request body post.id");
    }

    @Test
    void update_shouldThrowPostNotFoundException_whenPostDoesNotExist() {
        var dto = new PostUpdateRequestDto(999L, "Title", "Text", List.of());

        assertThatThrownBy(() -> postService.update(999L, dto))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void delete_shouldRemovePost() {
        var created = postService.create(new PostCreateRequestDto("To delete", "Text", List.of("tag")));
        Long postId = created.getId();

        postService.delete(postId);

        assertThatThrownBy(() -> postService.findOne(postId))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void delete_shouldThrowPostNotFoundException_whenPostDoesNotExist() {
        assertThatThrownBy(() -> postService.delete(999L))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void addLike_shouldIncrementLikesCount() {
        var created = postService.create(new PostCreateRequestDto("Post", "Text", List.of()));
        Long postId = created.getId();

        Integer newLikes = postService.addLike(postId);
        assertThat(newLikes).isEqualTo(1);

        PostResponseDto updated = postService.findOne(postId);
        assertThat(updated.getLikesCount()).isEqualTo(1);
    }

    @Test
    void addLike_shouldThrowPostNotFoundException_whenPostDoesNotExist() {
        assertThatThrownBy(() -> postService.addLike(999L))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void findAll_shouldReturnPaginatedPosts() {
        postService.create(new PostCreateRequestDto("Post 1", "Text 1", List.of("a")));
        postService.create(new PostCreateRequestDto("Post 2", "Text 2", List.of("b")));
        postService.create(new PostCreateRequestDto("Post 3", "Text 3", List.of("a", "b")));

        var requestDto = new PostListGetRequestDto(null, 1, 2);

        PostListResponseDto result = postService.findAll(requestDto);
        assertThat(result.posts()).hasSize(2);
    }

    @Test
    void findAll_shouldFilterBySearchTextAndTags() {
        postService.create(new PostCreateRequestDto("Java Guide", "Learn Java", List.of("java", "tutorial")));
        postService.create(new PostCreateRequestDto("Spring Boot", "Build apps", List.of("spring", "java")));
        postService.create(new PostCreateRequestDto("Python Tips", "Scripting", List.of("python")));

        var requestDto = new PostListGetRequestDto("Java #java", 1, 10);
        PostListResponseDto result = postService.findAll(requestDto);

        assertThat(result.posts()).hasSize(2);
        assertThat(result.posts().get(0).getTitle()).containsIgnoringCase("Java");
        assertThat(result.posts().get(1).getTitle()).containsIgnoringCase("Spring");
    }

    private void insertPost(Long id, String title, String text, int likes, int comments) {
        jdbcTemplate.update(
                "INSERT INTO posts (id, title, text, likes_count, comments_count) VALUES (?, ?, ?, ?, ?)",
                id, title, text, likes, comments
        );
    }

    private void insertTag(Long id, String name) {
        jdbcTemplate.update("INSERT INTO tags (id, name) VALUES (?, ?)", id, name);
    }

    private void linkPostWithTag(Long postId, Long tagId) {
        jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", postId, tagId);
    }
}
