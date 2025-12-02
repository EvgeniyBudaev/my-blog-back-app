package ru.yandex.practicum.configuration;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import ru.yandex.practicum.repository.CommentRepository;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.repository.TagRepository;
import ru.yandex.practicum.service.mapper.PostMapper;

@Configuration
@ComponentScan(basePackages = {
        "ru.yandex.practicum.controller",
        "ru.yandex.practicum.service",
        "ru.yandex.practicum.exception"
})
@EnableWebMvc
@Profile("exception")
public class GlobalExceptionHandlerITConfig {
    @Bean
    protected PostMapper mockedPostFactory() {
        return Mockito.mock(PostMapper.class);
    }

    @Bean
    protected PostRepository mockedPostRepository() {
        return Mockito.mock(PostRepository.class);
    }

    @Bean
    protected CommentRepository mockedCommentRepository() {
        return Mockito.mock(CommentRepository.class);
    }

    @Bean
    protected TagRepository mockedTagRepository() {
        return Mockito.mock(TagRepository.class);
    }
}
