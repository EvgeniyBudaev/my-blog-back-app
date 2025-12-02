package ru.yandex.practicum.configuration;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@ComponentScan("ru.yandex.practicum.repository.jdbc")
@Configuration
@EnableTransactionManagement
@Import(DataSourceConfiguration.class)
public class JdbcRepoITConfig {
}
