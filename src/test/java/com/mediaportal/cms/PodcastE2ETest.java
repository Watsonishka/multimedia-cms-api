package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

class PodcastE2ETest extends ApiTestSupport {

    @Test
    void createsListsEditsReadsAndDeletesArticle() throws Exception {
        String collection = "/api/articles";
        JsonNode created = create(collection, """
                {
                  "header": "Первая статья",
                  "text": "Исходный текст статьи.",
                  "authors": ["Анна Смирнова"]
                }
                """);
        String id = idOf(created);
        String path = collection + "/" + id;
        assertTrue(created.hasNonNull("publicationDate"));
        assertEquals(created, findById(request("GET", collection, null, 200), id));
        assertEquals(created, request("GET", path, null, 200));

        JsonNode updated = request("PUT", path, """
                {
                  "header": "Обновлённая статья",
                  "text": "Исправленный текст статьи.",
                  "authors": ["Иван Петров"]
                }
                """, 200);
        JsonNode fetched = request("GET", path, null, 200);
        assertEquals(updated, fetched);
        assertEquals(id, idOf(fetched));
        assertEquals("Обновлённая статья", fetched.path("header").asText());
        assertEquals("Исправленный текст статьи.", fetched.path("text").asText());
        assertEquals(1, fetched.path("authors").size());
        assertEquals("Иван Петров", fetched.path("authors").get(0).asText());
        assertEquals(created.path("publicationDate"), fetched.path("publicationDate"));

        request("DELETE", path, null, 204);
        assertNotFound(request("GET", path, null, 404));
    }

    @Test
    void createsListsEditsReadsAndDeletesVideo() throws Exception {
        String collection = "/api/videos";
        JsonNode created = create(collection, """
                {
                  "header": "Первое видео",
                  "url": "https://example.com/videos/first.mp4",
                  "duration": "PT5M"
                }
                """);
        String id = idOf(created);
        String path = collection + "/" + id;
        assertEquals(created, findById(request("GET", collection, null, 200), id));
        assertEquals(created, request("GET", path, null, 200));

        JsonNode updated = request("PUT", path, """
                {
                  "header": "Обновлённое видео",
                  "url": "https://example.com/videos/updated.mp4",
                  "duration": "PT8M30S"
                }
                """, 200);
        JsonNode fetched = request("GET", path, null, 200);
        assertEquals(updated, fetched);
        assertEquals(id, idOf(fetched));
        assertEquals("Обновлённое видео", fetched.path("header").asText());
        assertEquals("https://example.com/videos/updated.mp4", fetched.path("url").asText());
        assertDuration(fetched, "PT8M30S");

        request("DELETE", path, null, 204);
        assertNotFound(request("GET", path, null, 404));
    }

    @Test
    void createsExpandsRenamesReadsAndDeletesPodcast() throws Exception {
        JsonNode created = create(PODCASTS, PODCAST_BODY);
        String podcastId = idOf(created);
        String podcastPath = PODCASTS + "/" + podcastId;
        String episodesPath = podcastPath + "/episodes";

        assertEquals(1, created.path("episodes").size());
        JsonNode firstEpisode = created.path("episodes").get(0);
        String firstEpisodeId = idOf(firstEpisode);
        assertEpisode(firstEpisode, podcastId, 1);

        JsonNode secondEpisode = create(episodesPath, SECOND_EPISODE);
        String secondEpisodeId = idOf(secondEpisode);
        assertNotEquals(firstEpisodeId, secondEpisodeId);
        assertEpisode(secondEpisode, podcastId, 2);

        JsonNode renamed = request("PUT", podcastPath, RENAME_PODCAST, 200);
        assertRenamedPodcast(renamed, podcastId, firstEpisodeId, secondEpisodeId);

        JsonNode fetched = request("GET", podcastPath, null, 200);
        assertRenamedPodcast(fetched, podcastId, firstEpisodeId, secondEpisodeId);

        String secondEpisodePath = episodesPath + "/" + secondEpisodeId;
        JsonNode updatedEpisode = request("PUT", secondEpisodePath, """
                {
                  "header": "Обновлённый второй выпуск",
                  "url": "https://example.com/audio/updated.mp3",
                  "duration": "PT18M"
                }
                """, 200);
        assertEpisode(updatedEpisode, podcastId, 2);
        assertEquals(secondEpisodeId, idOf(updatedEpisode));
        assertEquals("Обновлённый второй выпуск", updatedEpisode.path("header").asText());
        assertEquals(updatedEpisode, request("GET", secondEpisodePath, null, 200));
        JsonNode listedEpisodes = request("GET", episodesPath, null, 200);
        assertEquals(2, listedEpisodes.size());
        assertEquals(updatedEpisode, findById(listedEpisodes, secondEpisodeId));

        request("DELETE", secondEpisodePath, null, 204);
        assertNotFound(request("GET", secondEpisodePath, null, 404));
        JsonNode remainingEpisodes = request("GET", episodesPath, null, 200);
        assertEquals(1, remainingEpisodes.size());
        assertEpisode(findById(remainingEpisodes, firstEpisodeId), podcastId, 1);

        request("DELETE", podcastPath, null, 204);

        assertNotFound(request("GET", podcastPath, null, 404));
        request("GET", episodesPath + "/" + firstEpisodeId, null, 404);
        request("GET", episodesPath + "/" + secondEpisodeId, null, 404);
    }

    private void assertRenamedPodcast(JsonNode podcast, String podcastId,
                                      String firstEpisodeId, String secondEpisodeId) {
        assertEquals(podcastId, idOf(podcast));
        assertEquals(NEW_PODCAST_HEADER, podcast.path("header").asText());

        JsonNode episodes = podcast.path("episodes");
        assertEquals(2, episodes.size());
        assertEpisode(findById(episodes, firstEpisodeId), podcastId, 1);
        assertEpisode(findById(episodes, secondEpisodeId), podcastId, 2);
    }
}
