package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EpisodeApiTest extends ApiTestSupport {

    private static final String UPDATE_EPISODE = """
            {
              "header": "Автотесты REST API",
              "url": "https://example.com/audio/episode-02-updated.mp3",
              "duration": "PT18M"
            }
            """;

    @Test
    void addsSecondEpisodeAndStripsOuterUrlSpaces() throws Exception {
        JsonNode podcast = create(PODCASTS, PODCAST_BODY);
        String podcastId = idOf(podcast);
        String firstId = idOf(podcast.path("episodes").get(0));

        String paddedEpisode = SECOND_EPISODE.replace(
                "https://example.com/audio/episode-02.mp3",
                "  https://example.com/audio/episode-02.mp3  ");
        JsonNode second = create(episodesPath(podcastId), paddedEpisode);
        assertEpisode(second, podcastId, 2);
        assertSecondEpisodeData(second);

        JsonNode episodes = request("GET", PODCASTS + "/" + podcastId, null, 200)
                .path("episodes");

        assertEquals(2, episodes.size());
        assertEpisode(findById(episodes, firstId), podcastId, 1);
        assertEquals(second, findById(episodes, idOf(second)));
    }

    @Test
    void listsEpisodesInOrderAndReadsSecondEpisode() throws Exception {
        String podcastId = idOf(create(PODCASTS, PODCAST_BODY));
        String path = episodesPath(podcastId);
        String episodeId = idOf(create(path, SECOND_EPISODE));

        JsonNode episodes = request("GET", path, null, 200);

        assertEquals(2, episodes.size());
        assertEpisode(episodes.get(0), podcastId, 1);
        assertEpisode(episodes.get(1), podcastId, 2);
        assertEquals(episodeId, idOf(episodes.get(1)));

        JsonNode second = request("GET", path + "/" + episodeId, null, 200);
        assertEquals(episodeId, idOf(second));
        assertEpisode(second, podcastId, 2);
        assertSecondEpisodeData(second);
    }

    @Test
    void updatesEpisodeAndKeepsItsNumberAndPodcast() throws Exception {
        String podcastId = idOf(create(PODCASTS, PODCAST_BODY));
        String collection = episodesPath(podcastId);
        String episodeId = idOf(create(collection, SECOND_EPISODE));
        String path = collection + "/" + episodeId;

        JsonNode updated = request("PUT", path, UPDATE_EPISODE, 200);

        assertEquals(episodeId, idOf(updated));
        assertEpisode(updated, podcastId, 2);
        assertEquals("Автотесты REST API", updated.path("header").asText());
        assertEquals("https://example.com/audio/episode-02-updated.mp3",
                updated.path("url").asText());
        assertDuration(updated, "PT18M");
        assertEquals(updated, request("GET", path, null, 200));
    }

    @Test
    void deletesSecondEpisodeAndKeepsFirstEpisode() throws Exception {
        JsonNode podcast = create(PODCASTS, PODCAST_BODY);
        String podcastId = idOf(podcast);
        String firstId = idOf(podcast.path("episodes").get(0));
        String collection = episodesPath(podcastId);
        String secondPath = collection + "/" + idOf(create(collection, SECOND_EPISODE));

        request("DELETE", secondPath, null, 204);

        assertNotFound(request("GET", secondPath, null, 404));
        JsonNode remaining = request("GET", collection, null, 200);
        assertEquals(1, remaining.size());
        assertEpisode(findById(remaining, firstId), podcastId, 1);
    }

    @Test
    void cannotAddEpisodeToMissingPodcast() throws Exception {
        JsonNode response = request("POST", episodesPath(UUID.randomUUID().toString()),
                SECOND_EPISODE, 404);

        assertNotFound(response);
    }

    @Test
    void rejectsEpisodeUrlWithoutMediaPath() throws Exception {
        String podcastId = idOf(create(PODCASTS, PODCAST_BODY));
        String invalidEpisode = SECOND_EPISODE.replace(
                "https://example.com/audio/episode-02.mp3", "https://example.com/");
        assertValidationError(request("POST", episodesPath(podcastId), invalidEpisode, 400), "url");
    }

    @Test
    void rejectsDurationAboveStorageLimit() throws Exception {
        String podcastId = idOf(create(PODCASTS, PODCAST_BODY));
        String invalidEpisode = SECOND_EPISODE.replace("PT15M30S", "PT1000000000000S");

        assertValidationError(request("POST", episodesPath(podcastId), invalidEpisode, 400), "duration");
    }

    @Test
    void rejectsZeroDuration() throws Exception {
        String podcastId = idOf(create(PODCASTS, PODCAST_BODY));
        String invalidEpisode = SECOND_EPISODE.replace("PT15M30S", "PT0S");

        JsonNode response = request("POST", episodesPath(podcastId), invalidEpisode, 400);

        assertValidationError(response, "duration");
    }

    @Test
    void cannotReadEpisodeThroughAnotherPodcast() throws Exception {
        checkWrongPodcast("GET", null);
    }

    @Test
    void cannotUpdateEpisodeThroughAnotherPodcast() throws Exception {
        checkWrongPodcast("PUT", UPDATE_EPISODE);
    }

    @Test
    void cannotDeleteEpisodeThroughAnotherPodcast() throws Exception {
        checkWrongPodcast("DELETE", null);
    }

    private void checkWrongPodcast(String method, String body) throws Exception {
        JsonNode firstPodcast = create(PODCASTS, PODCAST_BODY);
        String secondPodcastId = idOf(create(PODCASTS, PODCAST_BODY));
        JsonNode originalEpisode = firstPodcast.path("episodes").get(0);
        String episodeId = idOf(originalEpisode);

        String wrongPath = episodesPath(secondPodcastId) + "/" + episodeId;
        String correctPath = episodesPath(idOf(firstPodcast)) + "/" + episodeId;

        assertNotFound(request(method, wrongPath, body, 404));
        assertEquals(originalEpisode, request("GET", correctPath, null, 200));
    }

    private String episodesPath(String podcastId) {
        return PODCASTS + "/" + podcastId + "/episodes";
    }

    private void assertSecondEpisodeData(JsonNode episode) {
        assertEquals("Как проверить REST API", episode.path("header").asText());
        assertEquals("https://example.com/audio/episode-02.mp3",
                episode.path("url").asText());
        assertDuration(episode, "PT15M30S");
    }
}
