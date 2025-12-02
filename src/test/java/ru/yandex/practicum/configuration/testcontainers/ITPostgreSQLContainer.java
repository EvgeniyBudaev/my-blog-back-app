package ru.yandex.practicum.configuration.testcontainers;

import org.testcontainers.containers.PostgreSQLContainer;

public class ITPostgreSQLContainer extends PostgreSQLContainer<ITPostgreSQLContainer> {
    private static final String IMAGE_VERSION = "postgres:16-alpine";
    private static final String DATABASE_NAME = "postgres";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "root";

    public static ITPostgreSQLContainer container = new ITPostgreSQLContainer()
            .withDatabaseName(DATABASE_NAME)
            .withUsername(USERNAME)
            .withPassword(PASSWORD);

    public ITPostgreSQLContainer() {
        super(IMAGE_VERSION);
    }
}