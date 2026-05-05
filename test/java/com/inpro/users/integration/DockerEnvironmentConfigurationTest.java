package com.inpro.users.integration;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;

class DockerEnvironmentConfigurationTest {

    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void shouldDefineDockerProfileUsingEnvironmentVariables() throws IOException {
        String dockerProfile = read("main/resources/application-docker.yml");

        assertThat(dockerProfile).contains(
                "jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}",
                "username: ${DB_USERNAME}",
                "password: ${DB_PASSWORD}",
                "ddl-auto: ${JPA_DDL_AUTO}",
                "show-sql: ${JPA_SHOW_SQL}",
                "format_sql: ${JPA_FORMAT_SQL}"
        );
    }

    @Test
    void shouldComposeAppAndDatabaseWithHealthchecksVolumeAndBridgeNetwork() throws IOException {
        String compose = read("docker-compose.yml");

        assertThat(compose).contains(
                "SPRING_PROFILES_ACTIVE: docker",
                "DB_PASSWORD: ${DB_PASSWORD}",
                "POSTGRES_PASSWORD: ${DB_PASSWORD}",
                "condition: service_healthy",
                "postgres-data:/var/lib/postgresql/data",
                "driver: bridge",
                "healthcheck:"
        );
        assertThat(compose).doesNotContain("userspass");
    }

    @Test
    void shouldDocumentAllEnvironmentVariablesWithoutRealSecrets() throws IOException {
        String envExample = read(".env.example");

        Set<String> requiredVariables = Set.of(
                "APP_PORT",
                "DB_HOST",
                "DB_PORT",
                "DB_NAME",
                "DB_USERNAME",
                "DB_PASSWORD",
                "JPA_DDL_AUTO",
                "JPA_SHOW_SQL",
                "JPA_FORMAT_SQL"
        );

        for (String variable : requiredVariables) {
            assertThat(envExample).contains(variable + "=");
        }
        assertThat(envExample).contains("DB_PASSWORD=change-me");
        assertThat(envExample).doesNotContain("userspass");
    }

    @Test
    void shouldProvideStartAndStopScriptsForDockerStack() throws IOException {
        String startScript = read("scripts/start.ps1");
        String stopScript = read("scripts/stop.ps1");

        assertThat(startScript).contains("docker @args", "compose", "up", "-d", "--build");
        assertThat(startScript).contains("DB_PASSWORD=change-me");
        assertThat(stopScript).contains("docker @args", "compose", "down");
    }

    private String read(String relativePath) throws IOException {
        return Files.readString(ROOT.resolve(relativePath));
    }
}
