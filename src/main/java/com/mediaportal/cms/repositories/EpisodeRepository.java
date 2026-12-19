package com.mediaportal.cms.repositories;

import com.mediaportal.cms.models.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EpisodeRepository extends JpaRepository<Episode, UUID> {

    @Query("SELECT COALESCE(MAX(e.number), 0) FROM Episode e WHERE e.podcast.id = :podcastId")
    int findMaxNumberByPodcastId(@Param("podcastId") UUID podcastId);

    List<Episode> findByPodcastIdOrderByNumberAsc(UUID podcastId);

    boolean existsByIdAndPodcast_Id(UUID id, UUID podcastId);
}
