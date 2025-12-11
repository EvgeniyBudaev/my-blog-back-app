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

import java.util.*;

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
        jdbcTemplate.execute("TRUNCATE TABLE post_tag, comments, tags, posts RESTART IDENTITY CASCADE");
    }

    @Test
    void getPosts_inCaseTwoPagesFound_success() throws Exception {
        insertPosts(10);

        var search = "";
        var pageSize = "5";

        var firstPageNo = "1";
        var firstPageRequestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, firstPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );
        var secondPageNo = "2";
        var secondPageRequestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, secondPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );

        var responseFirstPage = mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(firstPageRequestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(Integer.valueOf(pageSize)))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(1))
                .andReturn().getResponse().getContentAsString();
        var parsedFirstPage = objectMapper.readValue(responseFirstPage, PostListResponseDto.class);

        var responseSecondPage = mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(secondPageRequestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(Integer.valueOf(pageSize)))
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
                () -> assertTrue(postDto.getLikesCount() > 0),
                () -> {
                    assertNotNull(postDto.getCommentsCount());
                    if (postDto.getId() == 10) {
                        assertEquals(1, postDto.getCommentsCount());
                    }
                },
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
        insertPosts(10);

        var search = "!!!!";
        var firstPageNo = "1";
        var pageSize = "5";
        var requestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, firstPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );

        mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts.length()").value(0))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void getPosts_inCaseSinglePostFound_success() throws Exception {
        insertPosts(10);

        var search = "кст длинной 150 сим";
        var firstPageNo = "1";
        var pageSize = "100";
        var requestParams = Map.of(
                PostListGetRequestDto.Fields.search, search,
                PostListGetRequestDto.Fields.pageNumber, firstPageNo,
                PostListGetRequestDto.Fields.pageSize, pageSize
        );

        mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts").isArray())
                .andExpect(jsonPath("$.posts[0].id").value(10))
                .andExpect(jsonPath("$.posts[0].title").value("Тестовый заголовок 10"))
                .andExpect(jsonPath("$.posts[0].text").value("Тут лежит текст длинной 150 символов"))
                .andExpect(jsonPath("$.posts[0].text").isNotEmpty())
                .andExpect(jsonPath("$.posts[0].likesCount").value(30))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(1))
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

        mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(requestParams)))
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

        mockMvc.perform(get(POSTS_ROOT).params(MultiValueMap.fromSingleValue(requestParams)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts.length()").value(1))
                .andExpect(jsonPath("$.posts[0].id").value(afterCreateParsedResponse.getId()))
                .andExpect(jsonPath("$.posts[0].title").value(afterCreateParsedResponse.getTitle()))
                .andExpect(jsonPath("$.posts[0].text").value(afterCreateParsedResponse.getText()))
                .andExpect(jsonPath("$.posts[0].likesCount").value(afterCreateParsedResponse.getLikesCount()))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(afterCreateParsedResponse.getCommentsCount()))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void updatePost_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var uri = POSTS_ROOT + "/" + 1;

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
                .andExpect(jsonPath("$.tags[0]").value(postUpdateDto.tags().getFirst()));

        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postUpdateDto.id()))
                .andExpect(jsonPath("$.title").value(postUpdateDto.title()))
                .andExpect(jsonPath("$.text").value(postUpdateDto.text()))
                .andExpect(jsonPath("$.likesCount").value(postBeforeUpdate.getLikesCount()))
                .andExpect(jsonPath("$.commentsCount").value(1))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags.length()").value(1))
                .andExpect(jsonPath("$.tags[0]").value(postUpdateDto.tags().getFirst()));
    }

    @Test
    void addPostLike_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var uriGET = POSTS_ROOT + "/" + 1;

        var response = mockMvc.perform(get(uriGET))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var postBeforeUpdate = objectMapper.readValue(response, PostResponseDto.class);

        int expectedLikesCount = postBeforeUpdate.getLikesCount() + 1;
        var uriLikes = POSTS_ROOT + "/" + postBeforeUpdate.getId() + "/likes";

        response = mockMvc.perform(post(uriLikes))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(expectedLikesCount, Integer.parseInt(response));

        mockMvc.perform(get(uriGET))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likesCount").value(expectedLikesCount));
    }

    @Test
    void deletePost_inCasePostExists_success() throws Exception {
        insertSinglePost();

        var postIdToBeDeleted = "1";
        var uri = POSTS_ROOT + "/" + postIdToBeDeleted;

        mockMvc.perform(get(uri))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postIdToBeDeleted));

        mockMvc.perform(delete(uri))
                .andExpect(status().isOk());

        mockMvc.perform(get(uri)).andExpect(status().isNotFound());
    }

    private void insertPosts(int count) {
        for (int i = 1; i <= count; i++) {
            String title = "Тестовый заголовок " + i;
            String text = i == 10
                    ? "Тут лежит текст длинной 150 символов"
                    : "Это текст " + (i == 1 ? "первого" : (i == 2 ? "второго" : "тестового")) + " поста.";
            int likes = i == 1 ? 42 : (i == 10 ? 30 : 10);
            int comments = i == 1 || i == 10 ? 1 : 0;
            jdbcTemplate.update(
                    "INSERT INTO posts (title, text, likes_count, comments_count) VALUES (?, ?, ?, ?)",
                    title, text, likes, comments
            );

            if (i == 1 || i == 8) {
                jdbcTemplate.update("INSERT INTO tags (title) VALUES ('test_tag_1') ON CONFLICT DO NOTHING");
                jdbcTemplate.update("INSERT INTO tags (title) VALUES ('test_tag_2') ON CONFLICT DO NOTHING");

                Long tag1Id = jdbcTemplate.queryForObject("SELECT id FROM tags WHERE title = 'test_tag_1'", Long.class);
                Long tag2Id = jdbcTemplate.queryForObject("SELECT id FROM tags WHERE title = 'test_tag_2'", Long.class);

                jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", (long) i, tag1Id);
                jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", (long) i, tag2Id);
            }

            if (i == 1 || i == 10) {
                jdbcTemplate.update("INSERT INTO comments (post_id, text) VALUES (?, ?)", i, "Комментарий к посту " + i);
            }
        }
    }

    private void insertSinglePost() {
        jdbcTemplate.update(
                "INSERT INTO posts (title, text, likes_count, comments_count) VALUES (?, ?, ?, ?)",
                "Тестовый заголовок 1",
                "Это текст первого тестового поста.",
                42,
                1
        );

        jdbcTemplate.update("INSERT INTO tags (title) VALUES ('test_tag_1') ON CONFLICT DO NOTHING");
        jdbcTemplate.update("INSERT INTO tags (title) VALUES ('test_tag_2') ON CONFLICT DO NOTHING");

        Long tag1Id = jdbcTemplate.queryForObject("SELECT id FROM tags WHERE title = 'test_tag_1'", Long.class);
        Long tag2Id = jdbcTemplate.queryForObject("SELECT id FROM tags WHERE title = 'test_tag_2'", Long.class);

        jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1L, tag1Id);
        jdbcTemplate.update("INSERT INTO post_tag (post_id, tag_id) VALUES (?, ?)", 1L, tag2Id);

        jdbcTemplate.update("INSERT INTO comments (post_id, text) VALUES (?, ?)", 1, "Комментарий к посту 1");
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
