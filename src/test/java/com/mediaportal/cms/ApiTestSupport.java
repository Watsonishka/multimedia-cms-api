package com.mediaportal.cms;

import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:postgresql://localhost:5432/multimedia_cms_test",
                "spring.datasource.username=cms",
                "spring.datasource.password=${TEST_DB_PASSWORD:cms_local_dev}"
        }
)
abstract class ApiTestSupport {

    static final String PODCASTS = "/api/podcasts";

    static final String FIRST_EPISODE = """
            {
              "header": "Зачем нужны миграции базы данных",
              "url": "https://example.com/audio/episode-01.mp3",
              "duration": "PT12M"
            }
            """;

    static final String SECOND_EPISODE = """
            {
              "header": "Как проверить REST API",
              "url": "https://example.com/audio/episode-02.mp3",
              "duration": "PT15M30S"
            }
            """;

    static final String PODCAST_BODY = """
            {
              "header": "Бэкенд для начинающих",
              "episodes": [%s]
            }
            """.formatted(FIRST_EPISODE);

    static final String NEW_PODCAST_HEADER = "Разработка бэкенда на Java";

    static final String RENAME_PODCAST = """
            {"header": "Разработка бэкенда на Java"}
            """;

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final Deque<String> createdPaths = new ArrayDeque<>();

    JsonNode create(String collectionPath, String body) throws Exception {
        JsonNode response = request("POST", collectionPath, body, 201);
        createdPaths.push(collectionPath + "/" + idOf(response));
        return response;
    }

    JsonNode request(String method, String path, String body, int expectedStatus)
            throws Exception {
        return request(method, path, body, "application/json", expectedStatus);
    }

    JsonNode request(String method, String path, String body, String contentType, int expectedStatus)
            throws Exception {
        HttpResponse<String> response = send(method, path, body, contentType);

        assertEquals(expectedStatus, response.statusCode(),
                () -> method + " " + path + "\nОтвет: " + response.body());

        return response.body().isBlank() ? null : jsonMapper.readTree(response.body());
    }

    private HttpResponse<String> send(String method, String path, String body, String contentType)
            throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");

        if (body != null) {
            request.header("Content-Type", contentType);
        }

        request.method(method, body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));

        return client.send(request.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @AfterEach
    void deleteCreatedRecords() {
        assertAll("Очистка созданных записей", createdPaths.stream().map(path -> () -> {
            HttpResponse<String> response = send("DELETE", path, null, "application/json");
            assertTrue(response.statusCode() == 204 || response.statusCode() == 404,
                    () -> "DELETE " + path + ": " + response.statusCode()
                            + " " + response.body());
        }));
    }

    static String idOf(JsonNode node) {
        return UUID.fromString(node.path("id").asText()).toString();
    }

    static JsonNode findById(JsonNode items, String expectedId) {
        assertTrue(items.isArray());
        for (JsonNode item : items) {
            if (expectedId.equals(item.path("id").asText())) {
                return item;
            }
        }
        throw new AssertionError("ID " + expectedId + " отсутствует в " + items);
    }

    static void assertValidationError(JsonNode response, String expectedField) {
        assertEquals("VALIDATION_ERROR", response.path("code").asText());

        for (JsonNode error : response.path("errors")) {
            if (expectedField.equalsIgnoreCase(error.path("field").asText())) {
                return;
            }
        }
        fail("Нет ошибки для поля " + expectedField + ": " + response);
    }

    static void assertNotFound(JsonNode response) {
        assertEquals("NOT_FOUND", response.path("code").asText());
    }

    static void assertDuration(JsonNode response, String expected) {
        assertEquals(Duration.parse(expected),
                Duration.parse(response.path("duration").asText()));
    }

    static void assertEpisode(JsonNode episode, String podcastId, int number) {
        idOf(episode);
        assertEquals(podcastId, episode.path("podcastId").asText());
        assertEquals(number, episode.path("number").asInt());
    }
}
