package ru.yandex.practicum.exception.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.controller.CommentController;
import ru.yandex.practicum.controller.PostController;
import ru.yandex.practicum.repository.CommentRepository;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.repository.TagRepository;
import ru.yandex.practicum.service.impl.CommentServiceImpl;
import ru.yandex.practicum.service.impl.ImageServiceImpl;
import ru.yandex.practicum.service.impl.PostServiceImpl;
import ru.yandex.practicum.service.mapper.PostMapper;

@Import({
        CommentServiceImpl.class,
        ImageServiceImpl.class,
        PostMapper.class,
        PostServiceImpl.class
})
@WebMvcTest({CommentController.class, PostController.class})
public abstract class AbstractGlobalExceptionHandlerIT {

    protected static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected CommentRepository mockedCommentRepository;
    @MockitoBean
    protected PostRepository mockedPostRepository;
    @MockitoBean
    protected TagRepository tagRepository;
}