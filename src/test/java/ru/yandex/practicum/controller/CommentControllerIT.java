package ru.yandex.practicum.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import ru.yandex.practicum.controller.dto.comment.request.CommentCreateRequestDto;
import ru.yandex.practicum.controller.dto.comment.response.CommentResponseDto;

import java.text.MessageFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("Integration tests for CommentController")
public class CommentControllerIT extends AbstractControllerIT {
    private final static String COMMENTS_ROOT_PATTERN = "/api/posts/{0}/comments";

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("TRUNCATE TABLE comments, posts, post_tag, tags RESTART IDENTITY CASCADE");


        jdbcTemplate.update("""
        INSERT INTO posts (id, title, text)
        VALUES (1, 'Тестовый пост', 'Содержимое тестового поста')
        """);

        List<String> comments = List.of(
                "Это первый комментарий к тестовому посту.",
                "Отличная статья! Спасибо за информацию.",
                "Как можно это применить на практике?",
                "Интересная тема.",
                "Буду ждать продолжения."
        );

        for (String text : comments) {
            jdbcTemplate.update("INSERT INTO comments (post_id, text) VALUES (?, ?)", 1L, text);
        }
    }

    @Test
    void getPostComments_inCasePostHas5Comments_mustBeSortedById_success() throws Exception {
        var uri = MessageFormat.format(COMMENTS_ROOT_PATTERN, 1L);
        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].postId").value(1))
                .andExpect(jsonPath("$[0].text").value("Это первый комментарий к тестовому посту."))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].postId").value(1))
                .andExpect(jsonPath("$[1].text").value("Отличная статья! Спасибо за информацию."));
    }

    @Test
    void getPostComment_inCasePostWithItsCommentExist_success() throws Exception {
        var uri = MessageFormat.format(COMMENTS_ROOT_PATTERN, 1L) + "/5";
        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.text").value("Буду ждать продолжения."));
    }

    @Test
    void createPostComment_inCasePostExists_success() throws Exception {
        var uri = MessageFormat.format(COMMENTS_ROOT_PATTERN, 1L);
        var commentCreateDto = new CommentCreateRequestDto(1L, "самый новый коментарий, новее нет");
        var requestBody = objectMapper.writeValueAsString(commentCreateDto);
        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.text").value(commentCreateDto.text()))
                .andExpect(jsonPath("$.postId").value(commentCreateDto.postId()));
    }

    @Test
    void updatePostComment_inCasePostAndCommentExist_success() throws Exception {
        var uri = MessageFormat.format(COMMENTS_ROOT_PATTERN, 1L) + "/3";
        var responseBeforeUpdate = mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.postId").value(1))
                .andExpect(jsonPath("$.text").value("Как можно это применить на практике?"))
                .andReturn().getResponse().getContentAsString();
        var commentBeforeUpdate = objectMapper.readValue(responseBeforeUpdate, CommentResponseDto.class);
        assertNotNull(commentBeforeUpdate);

        var updateDto = new CommentResponseDto(
                commentBeforeUpdate.id(),
                commentBeforeUpdate.postId(),
                commentBeforeUpdate.text() + " -> TEXT_UPDATED"
        );
        var requestUpdateBody = objectMapper.writeValueAsString(updateDto);
        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(commentBeforeUpdate.id()))
                .andExpect(jsonPath("$.postId").value(commentBeforeUpdate.postId()))
                .andExpect(jsonPath("$.text").value(updateDto.text()));
        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(updateDto.text()));
    }

    @Test
    void deletePostComment_inCasePostAndCommentExists_success() throws Exception {
        var uri = MessageFormat.format(COMMENTS_ROOT_PATTERN, 1) + "/3";
        mockMvc.perform(delete(uri))
                .andExpect(status().isOk());
        mockMvc.perform(get(uri)).andExpect(status().isNotFound());
    }
}