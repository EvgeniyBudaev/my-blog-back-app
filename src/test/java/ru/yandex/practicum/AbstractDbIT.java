package ru.yandex.practicum;

import org.junit.jupiter.api.extension.ExtendWith;
import ru.yandex.practicum.configuration.testcontainers.ext.DbSetupExtension;

@ExtendWith(DbSetupExtension.class)
public abstract class AbstractDbIT {
}
