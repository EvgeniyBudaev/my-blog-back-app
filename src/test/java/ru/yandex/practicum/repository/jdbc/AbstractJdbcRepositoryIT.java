package ru.yandex.practicum.repository.jdbc;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import ru.yandex.practicum.AbstractDbIT;

@SpringBootTest
@TestPropertySource("classpath:application-test.properties")
public class AbstractJdbcRepositoryIT extends AbstractDbIT {
}
