package ru.yandex.practicum.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import ru.yandex.practicum.controller.dto.post.request.PostCreateRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostListGetRequestDto;
import ru.yandex.practicum.controller.dto.post.request.PostUpdateRequestDto;
import ru.yandex.practicum.controller.dto.post.response.PostListResponseDto;
import ru.yandex.practicum.controller.dto.post.response.PostResponseDto;
import ru.yandex.practicum.service.mapper.PostMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("Integration tests for PostController")
public class PostControllerIT extends AbstractControllerIT {
    private final static String POSTS_ROOT = "/api/posts";

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM post_tag");
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM posts");

        jdbcTemplate.update("""
        INSERT INTO posts (id, title, text, likes_count, comments_count) VALUES
            (1, 'Введение в Spring Boot', 'Spring Boot упрощает создание standalone-приложений...', 5, 3),
            (2, 'Работа с базами данных в Java', 'В этом посте рассмотрим, как подключить PostgreSQL...', 2, 1),
            (3, 'REST API best practices', 'Как правильно проектировать RESTful API...', 10, 0)
        """);

        jdbcTemplate.update("""
        INSERT INTO tags (id, title) VALUES
            (1, 'spring'),
            (2, 'java'),
            (3, 'rest'),
            (4, 'postgresql')
        """);

        jdbcTemplate.update("""
        INSERT INTO post_tag (post_id, tag_id) VALUES
            (1, 1), (1, 2),
            (2, 2), (2, 4),
            (3, 2), (3, 3)
        """);

        jdbcTemplate.update("""
        INSERT INTO comments (post_id, text) VALUES
            (1, 'Отличное введение!'),
            (1, 'Жду продолжения.'),
            (1, 'Спасибо за примеры кода.'),
            (2, 'Полезная информация о настройке DataSource.')
        """);
    }

    @Test
    void getPosts_inCaseTwoPagesFound_success() throws Exception {
        insertTenPosts();

        var search = "";
        var pageSize = "5";
        var firstPageNo = "1";
        var secondPageNo = "2";

        var firstPageRequestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, firstPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );

        var secondPageRequestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, secondPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );

        var responseFirstPage = mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(firstPageRequestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(5))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(1))
                .andReturn().getResponse().getContentAsString();

        var parsedFirstPage = objectMapper.readValue(responseFirstPage, PostListResponseDto.class);

        var responseSecondPage = mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(secondPageRequestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(5))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(true))
                .andExpect(jsonPath("$.lastPage").value(1))
                .andReturn().getResponse().getContentAsString();

        var parsedSecondPage = objectMapper.readValue(responseSecondPage, PostListResponseDto.class);

        var allPostsSet = new HashSet<>(parsedFirstPage.posts());
        allPostsSet.addAll(parsedSecondPage.posts());
        assertEquals(10, allPostsSet.size());

        allPostsSet.forEach(postDto -> Assertions.assertAll(
                () -> assertNotNull(postDto.getId()),
                () -> assertTrue(postDto.getLikesCount() >= 0),
                () -> assertNotNull(postDto.getCommentsCount()),
                () -> assertFalse(postDto.getTitle().isEmpty()),
                () -> {
                    assertNotNull(postDto.getTags());
                    if (postDto.getId() == 8) {
                        assertEquals(2, postDto.getTags().size());
                        assertTrue(postDto.getTags().containsAll(Set.of("test_tag_1", "test_tag_2")));
                    }
                },
                () -> assertFalse(postDto.getText().isEmpty()),
                () -> assertTrue(isValidPostText(postDto.getText()))
        ));
    }

    @Test
    void getPosts_inCaseNothingFound_success() throws Exception {
        insertTenPosts();

        var requestParams = Map.of(
                PostListGetRequestDto.Fields.search, "!!!!",
                PostListGetRequestDto.Fields.pageNumber, "1",
                PostListGetRequestDto.Fields.pageSize, "5"
        );

        mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(0))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void getPosts_inCaseSinglePostFound_success() throws Exception {
        insertTenPosts();

        var requestParams = Map.of(
                PostListGetRequestDto.Fields.search, "кст длинной 150 сим",
                PostListGetRequestDto.Fields.pageNumber, "1",
                PostListGetRequestDto.Fields.pageSize, "100"
        );

        mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts[0].id").value(10))
                .andExpect(jsonPath("$.posts[0].title").value("Тут лежит текст длинной 150 символов"))
                .andExpect(jsonPath("$.posts[0].text").isNotEmpty())
                .andExpect(jsonPath("$.posts[0].likesCount").value(30))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(1))
                .andExpect(jsonPath("$.posts.length()").value(1))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void createPost_success() throws Exception {
        var requestParams = Map.of(
                PostListGetRequestDto.Fields.search, "",
                PostListGetRequestDto.Fields.pageNumber, "1",
                PostListGetRequestDto.Fields.pageSize, "100"
        );

        mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts.length()").value(0));

        var postCreateDto = new PostCreateRequestDto("createPost_success", "void createPost_success() throws Exception", List.of("tag1"));
        var requestBody = objectMapper.writeValueAsString(postCreateDto);

        var afterCreateResponse = mockMvc.perform(post(POSTS_ROOT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value(postCreateDto.title()))
                .andExpect(jsonPath("$.text").value(postCreateDto.text()))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andReturn().getResponse().getContentAsString();

        var afterCreateParsedResponse = objectMapper.readValue(afterCreateResponse, PostResponseDto.class);

        mockMvc.perform(get(POSTS_ROOT).params(fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts.length()").value(1))
                .andExpect(jsonPath("$.posts[0].id").value(afterCreateParsedResponse.getId()))
                .andExpect(jsonPath("$.posts[0].title").value(afterCreateParsedResponse.getTitle()))
                .andExpect(jsonPath("$.posts[0].text").value(afterCreateParsedResponse.getText()))
                .andExpect(jsonPath("$.posts[0].likesCount").value(0))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(0))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void updatePost_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var uri = POSTS_ROOT + "/1";

        var responseBeforeUpdate = mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Тестовый заголовок 1"))
                .andExpect(jsonPath("$.text").value("Это текст первого тестового поста."))
                .andExpect(jsonPath("$.likesCount").value(42))
                .andExpect(jsonPath("$.commentsCount").value(1))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(2))
                .andReturn().getResponse().getContentAsString();

        var postBeforeUpdate = objectMapper.readValue(responseBeforeUpdate, PostResponseDto.class);
        assertTrue(postBeforeUpdate.getTags().containsAll(Set.of("test_tag_1", "test_tag_2")));

        var postUpdateDto = new PostUpdateRequestDto(
                postBeforeUpdate.getId(),
                postBeforeUpdate.getTitle() + " -> TITLE_UPDATED",
                "Совершенно иной текст. Да, и такое бывает!",
                List.of("tag1")
        );
        var requestUpdateBody = objectMapper.writeValueAsString(postUpdateDto);

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postBeforeUpdate.getId()))
                .andExpect(jsonPath("$.title").value(postUpdateDto.title()))
                .andExpect(jsonPath("$.text").value(postUpdateDto.text()))
                .andExpect(jsonPath("$.likesCount").value(postBeforeUpdate.getLikesCount()))
                .andExpect(jsonPath("$.commentsCount").value(1))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("tag1"));

        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postUpdateDto.id()))
                .andExpect(jsonPath("$.title").value(postUpdateDto.title()))
                .andExpect(jsonPath("$.text").value(postUpdateDto.text()))
                .andExpect(jsonPath("$.likesCount").value(postBeforeUpdate.getLikesCount()))
                .andExpect(jsonPath("$.commentsCount").value(1))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value("tag1"));
    }

    @Test
    void addPostLike_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var uriGet = POSTS_ROOT + "/1";
        var response = mockMvc.perform(get(uriGet))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        var postBeforeUpdate = objectMapper.readValue(response, PostResponseDto.class);
        int expectedLikesCount = postBeforeUpdate.getLikesCount() + 1;

        var uriLikes = POSTS_ROOT + "/1/likes";

        response = mockMvc.perform(post(uriLikes))
                // then
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(expectedLikesCount, Integer.valueOf(response));

        mockMvc.perform(get(uriGet))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postBeforeUpdate.getId()))
                .andExpect(jsonPath("$.likesCount").value(expectedLikesCount));
    }

    @Test
    void deletePost_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var uri = POSTS_ROOT + "/1";

        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(delete(uri))
                .andExpect(status().isOk());

        mockMvc.perform(get(uri))
                .andExpect(status().isNotFound());
    }

    private void insertTenPosts() {
        for (long i = 1; i <= 10; i++) {
            String title = "Тестовый заголовок " + i;
            String text = i == 10
                    ? "Тут лежит текст длинной 150 символов"
                    : "Это текст " + (i % 2 == 0 ? "чётного" : "нечётного") + " тестового поста.";
            int likes = (int) (i * 3 + 10);
            int comments = i % 3 == 0 ? 2 : (int) (i % 2);

            jdbcTemplate.update(
                    "INSERT INTO posts (id, title, text, likes_count, comments_count) VALUES (?, ?, ?, ?, ?)",
                    i, title, text, likes, comments
            );
        }

        jdbcTemplate.update("INSERT INTO tags (id, title) VALUES (1, 'test_tag_1'), (2, 'test_tag_2')");

        for (long postId = 1; postId <= 10; postId++) {
            jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, 1)", postId);
            if (postId == 1 || postId == 8) {
                jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, 2)", postId);
            }
        }

        jdbcTemplate.update("INSERT INTO comments (post_id, text) VALUES (10, 'Коммент к посту 10')");
    }

    private void insertSinglePost() {
        jdbcTemplate.update("""
            INSERT INTO posts (id, title, text, likes_count, comments_count)
            VALUES (1, 'Тестовый заголовок 1', 'Это текст первого тестового поста.', 42, 1)
        """);

        jdbcTemplate.update("""
            INSERT INTO tags (id, title) VALUES
                (1, 'test_tag_1'),
                (2, 'test_tag_2')
        """);

        jdbcTemplate.update("""
            INSERT INTO post_tag (post_id, tag_id) VALUES
                (1, 1),
                (1, 2)
        """);

        jdbcTemplate.update("""
            INSERT INTO comments (post_id, text) VALUES
                (1, 'Комментарий к первому посту')
        """);
    }

    private MultiValueMap<String, String> fromSingleValue(Map<String, String> map) {
        return MultiValueMap.fromSingleValue(map);
    }

    private boolean isValidPostText(String postText) {
        int maxPostTextSize = webApplicationContext.getBean(PostMapper.class).getTextMaxSize();
        var textLengthOverlimitStub = webApplicationContext.getBean(PostMapper.class).getTextLengthOverlimitStub();
        boolean hasAllowedLength = postText.length() < maxPostTextSize;
        boolean isCut = postText.contains(textLengthOverlimitStub)
                && (postText.length() == maxPostTextSize + textLengthOverlimitStub.length());
        return hasAllowedLength || isCut;
    }
}