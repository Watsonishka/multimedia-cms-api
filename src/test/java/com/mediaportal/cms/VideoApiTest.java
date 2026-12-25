package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VideoApiTest extends ApiTestSupport {

    private static final String VIDEOS = "/api/videos";
    private static final String HEADER = "Первый запуск PostgreSQL в Docker";
    private static final String URL = "https://example.com/videos/postgres-in-docker.mp4";
    private static final String DURATION = "PT5M30S";

    @Test
    void stripsOuterUrlSpacesWhenCreatingVideo() throws Exception {
        JsonNode created = create(VIDEOS, body(HEADER, "  " + URL + "  ", DURATION));
        String id = idOf(created);
        assertVideo(created, id, HEADER, URL, DURATION);

        JsonNode fetched = request("GET", VIDEOS + "/" + id, null, 200);
        assertVideo(fetched, id, HEADER, URL, DURATION);
    }

    @Test
    void listsCreatedVideo() throws Exception {
        String id = idOf(create(VIDEOS, body(HEADER, URL, DURATION)));

        JsonNode videos = request("GET", VIDEOS, null, 200);

        assertEquals(HEADER, findById(videos, id).path("header").asText());
    }

    @Test
    void updatesVideo() throws Exception {
        String id = idOf(create(VIDEOS, body(HEADER, URL, DURATION)));
        String path = VIDEOS + "/" + id;
        String newHeader = "Миграции Flyway на практике";
        String newUrl = "https://example.com/videos/flyway.mp4";
        String newDuration = "PT8M";

        JsonNode updated = request("PUT", path, body(newHeader, newUrl, newDuration), 200);
        assertVideo(updated, id, newHeader, newUrl, newDuration);

        JsonNode fetched = request("GET", path, null, 200);
        assertVideo(fetched, id, newHeader, newUrl, newDuration);
    }

    @Test
    void deletesVideo() throws Exception {
        String path = VIDEOS + "/" + idOf(create(VIDEOS, body(HEADER, URL, DURATION)));

        request("DELETE", path, null, 204);

        assertNotFound(request("GET", path, null, 404));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "не-ссылка",
            "ftp://example.com/videos/java.mp4",
            "https:///videos/java.mp4",
            "https://example.com/",
            "https://example.com/videos/my file.mp4",
            "   "
    })
    void rejectsInvalidUrl(String url) throws Exception {
        JsonNode response = request("POST", VIDEOS, body(HEADER, url, DURATION), 400);
        assertValidationError(response, "url");
    }

    @Test
    void rejectsZeroDuration() throws Exception {
        JsonNode response = request("POST", VIDEOS, body(HEADER, URL, "PT0S"), 400);
        assertValidationError(response, "duration");
    }

    @Test
    void returnsNotFoundForMissingVideo() throws Exception {
        assertNotFound(request("GET", VIDEOS + "/" + UUID.randomUUID(), null, 404));
    }

    private String body(String header, String url, String duration) {
        return """
                {
                  "header": "%s",
                  "url": "%s",
                  "duration": "%s"
                }
                """.formatted(header, url, duration);
    }

    private void assertVideo(JsonNode video, String id, String header,
                             String url, String duration) {
        assertEquals(id, idOf(video));
        assertEquals(header, video.path("header").asText());
        assertEquals(url, video.path("url").asText());
        assertDuration(video, duration);
    }
}
