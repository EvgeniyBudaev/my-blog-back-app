package ru.yandex.practicum.configuration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import ru.yandex.practicum.repository.CommentRepository;
import ru.yandex.practicum.repository.PostRepository;
import ru.yandex.practicum.repository.TagRepository;
import ru.yandex.practicum.repository.jdbc.CommentJdbcRepository;
import ru.yandex.practicum.repository.jdbc.PostJdbcRepository;
import ru.yandex.practicum.service.CommentService;
import ru.yandex.practicum.service.PostService;
import ru.yandex.practicum.service.impl.CommentServiceImpl;
import ru.yandex.practicum.service.impl.PostServiceImpl;
import ru.yandex.practicum.service.mapper.PostMapper;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@Import(DataSourceConfiguration.class)
public class ServiceIntegrationITConfig {
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public CommentRepository commentRepository(JdbcTemplate jdbcTemplate) {
        return new CommentJdbcRepository(jdbcTemplate);
    }

    @Bean
    public PostRepository postRepository(JdbcTemplate jdbcTemplate) {
        return new PostJdbcRepository(jdbcTemplate);
    }

    @Bean
    public CommentService commentService(CommentRepository commentRepository, PostRepository postRepository) {
        return new CommentServiceImpl(commentRepository, postRepository);
    }

    @Bean
    public PostService postService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            PostMapper postMapper,
            @Qualifier("mockedTagRepository") TagRepository tagRepository
    ) {
        return new PostServiceImpl(commentRepository, postRepository, postMapper, tagRepository);
    }
}
