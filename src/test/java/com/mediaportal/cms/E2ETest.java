package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

class E2ETest extends ApiTestSupport {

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