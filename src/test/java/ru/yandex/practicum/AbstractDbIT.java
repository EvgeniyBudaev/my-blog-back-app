package ru.yandex.practicum;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.yandex.practicum.config.testcontainers.ITPostgreSQLContainer;

@Testcontainers
@ImportTestcontainers(ITPostgreSQLContainer.class)
public abstract class AbstractDbIT {
    @Autowired
    protected JdbcTemplate jdbcTemplate;
}