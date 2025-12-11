package ru.yandex.practicum.config.testcontainers;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

public class ITPostgreSQLContainer extends PostgreSQLContainer<ITPostgreSQLContainer> {
    private static final String IMAGE_VERSION = "postgres:16.11-alpine3.22";
    private static final String DATABASE_NAME = "postgres";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "root";

    @Container
    @ServiceConnection
    public static ITPostgreSQLContainer container = new ITPostgreSQLContainer()
            .withDatabaseName(DATABASE_NAME)
            .withUsername(USERNAME)
            .withPassword(PASSWORD);

    public ITPostgreSQLContainer() {
        super(IMAGE_VERSION);
    }
}