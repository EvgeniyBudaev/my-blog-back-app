package ru.yandex.practicum.service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import ru.yandex.practicum.AbstractDbIT;
import ru.yandex.practicum.MyBlogBackAppApplication;

@SpringBootTest(classes = MyBlogBackAppApplication.class)
@TestPropertySource("classpath:application-test.properties")
public class AbstractJdbcServiceIT extends AbstractDbIT {
}
