package ru.yandex.practicum.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.yandex.practicum.controller.dto.comment.request.CommentCreateRequestDto;
import ru.yandex.practicum.controller.dto.comment.response.CommentResponseDto;
import ru.yandex.practicum.exception.CommentNotFoundException;
import ru.yandex.practicum.exception.InconsistentPostDataException;
import ru.yandex.practicum.exception.PostNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("Integration tests for CommentService")
public class CommentServiceIT extends AbstractJdbcServiceIT {
    @Autowired
    private CommentService commentService;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("TRUNCATE TABLE comments, posts, post_tag, tags RESTART IDENTITY CASCADE");
    }

    @Test
    void addPostComment_shouldCreateComment_whenPostExists() {
        Long postId = createPost("Test Post", "Test content");

        var requestDto = new CommentCreateRequestDto(postId, "Great post!");
        CommentResponseDto result = commentService.addPostComment(postId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.text()).isEqualTo("Great post!");
        assertThat(result.postId()).isEqualTo(postId);
        assertThat(result.id()).isNotNull();

        List<CommentResponseDto> comments = commentService.findPostComments(postId);
        assertThat(comments).hasSize(1);
        assertThat(comments.getFirst()).isEqualTo(result);
    }

    @Test
    void addPostComment_shouldThrowPostNotFoundException_whenPostDoesNotExist() {
        Long nonExistentPostId = 999L;
        var requestDto = new CommentCreateRequestDto(nonExistentPostId, "Nice!");

        assertThatThrownBy(() -> commentService.addPostComment(nonExistentPostId, requestDto))
                .isInstanceOf(PostNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void addPostComment_shouldThrowInconsistentPostDataException_whenPostIdMismatch() {
        Long pathPostId = 100L;
        var requestDto = new CommentCreateRequestDto(200L, "Oops!");

        assertThatThrownBy(() -> commentService.addPostComment(pathPostId, requestDto))
                .isInstanceOf(InconsistentPostDataException.class)
                .hasMessage("Request path post.id != dto.postId");
    }

    @Test
    void findPostComments_shouldReturnEmptyList_whenNoComments() {
        Long postId = 100L;
        List<CommentResponseDto> comments = commentService.findPostComments(postId);
        assertThat(comments).isEmpty();
    }

    @Test
    void findPostComment_shouldReturnComment_whenExists() {
        Long postId = createPost("Test Post", "Test content");
        var requestDto = new CommentCreateRequestDto(postId, "First!");
        CommentResponseDto created = commentService.addPostComment(postId, requestDto);
        Long commentId = created.id();

        CommentResponseDto found = commentService.findPostComment(postId, commentId);

        assertThat(found).isEqualTo(created);
    }

    @Test
    void findPostComment_shouldThrowCommentNotFoundException_whenCommentDoesNotExist() {
        Long postId = 100L;
        Long nonExistentCommentId = 999L;

        assertThatThrownBy(() -> commentService.findPostComment(postId, nonExistentCommentId))
                .isInstanceOf(CommentNotFoundException.class)
                .hasMessageContaining("post.id = 100")
                .hasMessageContaining("comment.id = 999");
    }

    @Test
    void updatePostComment_shouldUpdateComment_whenValid() {
        Long postId = createPost("Test Post", "Test content");
        var createDto = new CommentCreateRequestDto(postId, "Old text");
        CommentResponseDto created = commentService.addPostComment(postId, createDto);
        Long commentId = created.id();

        var updateDto = new CommentResponseDto(commentId, postId, "Updated text");

        CommentResponseDto updated = commentService.updatePostComment(postId, commentId, updateDto);

        assertThat(updated.text()).isEqualTo("Updated text");
        assertThat(updated.id()).isEqualTo(commentId);
        assertThat(updated.postId()).isEqualTo(postId);

        CommentResponseDto fromDb = commentService.findPostComment(postId, commentId);
        assertThat(fromDb.text()).isEqualTo("Updated text");
    }

    @Test
    void updatePostComment_shouldThrowInconsistentPostDataException_whenPostIdMismatch() {
        Long postId = createPost("Test Post", "Test content");
        var createDto = new CommentCreateRequestDto(postId, "Text");
        CommentResponseDto created = commentService.addPostComment(postId, createDto);

        var badDto = new CommentResponseDto(created.id(), 200L, "New text");

        assertThatThrownBy(() -> commentService.updatePostComment(postId, created.id(), badDto))
                .isInstanceOf(InconsistentPostDataException.class)
                .hasMessage("Request path post.id != dto.postId");
    }

    @Test
    void updatePostComment_shouldThrowCommentNotFoundException_whenCommentDoesNotExist() {
        Long postId = createPost("Test Post", "Test content");
        Long nonExistentCommentId = 999L;
        var dto = new CommentResponseDto(nonExistentCommentId, postId, "Text");

        assertThatThrownBy(() -> commentService.updatePostComment(postId, nonExistentCommentId, dto))
                .isInstanceOf(CommentNotFoundException.class);
    }

    @Test
    void deletePostComment_shouldRemoveComment_whenExists() {
        Long postId = createPost("Test Post", "Test content");
        var createDto = new CommentCreateRequestDto(postId, "To be deleted");
        CommentResponseDto created = commentService.addPostComment(postId, createDto);
        Long commentId = created.id();

        commentService.deletePostComment(postId, commentId);

        assertThatThrownBy(() -> commentService.findPostComment(postId, commentId))
                .isInstanceOf(CommentNotFoundException.class);
    }

    @Test
    void deletePostComment_shouldThrowCommentNotFoundException_whenCommentDoesNotExist() {
        Long postId = createPost("Test Post", "Test content");
        Long commentId = 999L;

        assertThatThrownBy(() -> commentService.deletePostComment(postId, commentId))
                .isInstanceOf(CommentNotFoundException.class);
    }

    private Long createPost(String title, String text) {
        jdbcTemplate.update(
                "INSERT INTO posts (title, text, likes_count, comments_count) VALUES (?, ?, 0, 0)",
                title, text
        );
        return jdbcTemplate.queryForObject("SELECT id FROM posts WHERE title = ?", Long.class, title);
    }
}
