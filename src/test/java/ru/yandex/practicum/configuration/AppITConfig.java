package ru.yandex.practicum.configuration;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@ComponentScan(
        basePackages = "ru.yandex.practicum.*",
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "ru.yandex.practicum.configuration.*")
)
@Configuration
@EnableWebMvc
@Import(DataSourceConfiguration.class)
public class AppITConfig {
}
