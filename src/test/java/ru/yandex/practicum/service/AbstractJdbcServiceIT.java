package ru.yandex.practicum.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.AbstractDbIT;
import ru.yandex.practicum.configuration.ServiceIntegrationITConfig;

@SpringJUnitConfig(ServiceIntegrationITConfig.class)
@TestPropertySource("classpath:application-test.properties")
public class AbstractJdbcServiceIT extends AbstractDbIT {
    @Autowired
    protected JdbcTemplate jdbcTemplate;
}
