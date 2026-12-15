package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PodcastApiTest extends ApiTestSupport {

    private static final String HEADER = "Бэкенд для начинающих";

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void createsAndReadsPodcastWithFirstEpisode() throws Exception {
        JsonNode created = create(PODCASTS, PODCAST_BODY);
        String podcastId = idOf(created);

        assertEquals(HEADER, created.path("header").asText());
        assertEquals(1, created.path("episodes").size());

        JsonNode firstEpisode = created.path("episodes").get(0);
        assertEpisode(firstEpisode, podcastId, 1);
        assertEquals("Зачем нужны миграции базы данных",
                firstEpisode.path("header").asText());
        assertEquals("https://example.com/audio/episode-01.mp3",
                firstEpisode.path("url").asText());
        assertDuration(firstEpisode, "PT12M");

        JsonNode fetched = request("GET", PODCASTS + "/" + podcastId, null, 200);
        assertEquals(podcastId, idOf(fetched));
        assertEquals(HEADER, fetched.path("header").asText());
        assertEquals(1, fetched.path("episodes").size());
        assertEquals(firstEpisode, findById(fetched.path("episodes"), idOf(firstEpisode)));
    }

    @Test
    void listsCreatedPodcast() throws Exception {
        String id = idOf(create(PODCASTS, PODCAST_BODY));

        JsonNode podcasts = request("GET", PODCASTS, null, 200);

        assertEquals(HEADER, findById(podcasts, id).path("header").asText());
    }

    @Test
    void renamesPodcastAndKeepsEpisode() throws Exception {
        JsonNode created = create(PODCASTS, PODCAST_BODY);
        String id = idOf(created);
        String path = PODCASTS + "/" + id;
        JsonNode originalEpisode = created.path("episodes").get(0);

        JsonNode updated = request("PUT", path, RENAME_PODCAST, 200);
        assertRenamedPodcast(updated, id, originalEpisode);

        JsonNode fetched = request("GET", path, null, 200);
        assertRenamedPodcast(fetched, id, originalEpisode);
    }

    @Test
    void deletesPodcastAndItsEpisodes() throws Exception {
        String id = idOf(create(PODCASTS, PODCAST_BODY));
        String path = PODCASTS + "/" + id;

        assertEquals(Long.valueOf(1), episodeCount(id));

        request("DELETE", path, null, 204);

        assertNotFound(request("GET", path, null, 404));
        assertEquals(Long.valueOf(0), episodeCount(id));
    }

    @Test
    void rejectsEmptyEpisodeList() throws Exception {
        String body = """
                {"header": "Бэкенд для начинающих", "episodes": []}
                """;

        assertValidationError(request("POST", PODCASTS, body, 400), "episodes");
    }

    @Test
    void doesNotSavePodcastWhenNestedEpisodeHasNoUrl() throws Exception {
        String podcastHeader = "Тестовый подкаст " + UUID.randomUUID();
        String episodeHeader = "Тестовый выпуск " + UUID.randomUUID();
        String body = """
                {
                  "header": "%s",
                  "episodes": [{"header": "%s", "duration": "PT12M"}]
                }
                """.formatted(podcastHeader, episodeHeader);

        JsonNode response = request("POST", PODCASTS, body, 400);

        assertEquals("VALIDATION_ERROR", response.path("code").asText());
        assertEquals(Long.valueOf(0), jdbc.queryForObject(
                "SELECT COUNT(*) FROM podcasts WHERE header = ?", Long.class, podcastHeader));
        assertEquals(Long.valueOf(0), jdbc.queryForObject(
                "SELECT COUNT(*) FROM episodes WHERE header = ?", Long.class, episodeHeader));
    }

    @Test
    void returnsNotFoundForMissingPodcast() throws Exception {
        assertNotFound(request("GET", PODCASTS + "/" + UUID.randomUUID(), null, 404));
    }

    private Long episodeCount(String podcastId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM episodes WHERE podcast_id = ?",
                Long.class, UUID.fromString(podcastId));
    }

    private void assertRenamedPodcast(JsonNode podcast, String id, JsonNode originalEpisode) {
        assertEquals(id, idOf(podcast));
        assertEquals(NEW_PODCAST_HEADER, podcast.path("header").asText());
        assertEquals(1, podcast.path("episodes").size());
        assertEquals(originalEpisode,
                findById(podcast.path("episodes"), idOf(originalEpisode)));
    }
}