package ru.yandex.practicum.exception.handler;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;

import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("PostController exception handler integration test")
public class PostControllerExceptionHandlerIT extends AbstractGlobalExceptionHandlerIT {
    private final static String POSTS_ROOT = "/api/posts";

    @Test
    void updatePost_handleInconsistentPostDataException() throws Exception {
        // given
        var uri = POSTS_ROOT + "/2";
        var requestUpdateBody = OBJECT_MAPPER.writeValueAsString(new PostUpdateRequestDto(1L, "", "", List.of()));
        // when
        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestUpdateBody))
                // then
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.UNPROCESSABLE_ENTITY.value()))
                .andExpect(jsonPath("$.message").value("Request path post.id != request body post.id"))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void updatePost_handlePostNotFoundException() throws Exception {
        // given
        var uri = POSTS_ROOT + "/1";
        var requestUpdateBody = OBJECT_MAPPER.writeValueAsString(new PostUpdateRequestDto(1L, "", "", List.of()));

        var expectedErrMessage = MessageFormat.format("Post.id = {0} does not exist", 1L);
        // when
        when(mockedPostRepository.update(any())).thenReturn(Optional.empty());

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestUpdateBody))
                // then
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value(expectedErrMessage))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void addPostLike_handlePostNotFoundException() throws Exception {
        // given
        var uri = POSTS_ROOT + "/1/likes";
        var expectedErrMessage = MessageFormat.format("Post.id = {0} does not exist", 1L);
        // when
        when(mockedPostRepository.incrementLikesCountById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(post(uri).contentType(MediaType.APPLICATION_JSON))
                // then
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value(expectedErrMessage))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void deletePost_handlePostNotFoundException() throws Exception {
        // given
        var uri = POSTS_ROOT + "/1";
        var expectedErrMessage = MessageFormat.format("Post.id = {0} does not exist", 1L);
        // when
        when(mockedPostRepository.deleteById(1L)).thenReturn(0);

        mockMvc.perform(delete(uri).contentType(MediaType.APPLICATION_JSON))
                // then
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value(expectedErrMessage))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void getPostImage_handlePostNotFoundException() throws Exception {
        // given
        var uri = POSTS_ROOT + "/1/image";
        var expectedErrMessage = MessageFormat.format("Post.id = {0} does not exist", 1L);
        // when
        when(mockedPostRepository.isExistById(1L)).thenReturn(false);

        mockMvc.perform(get(uri))
                // then
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value(expectedErrMessage))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
