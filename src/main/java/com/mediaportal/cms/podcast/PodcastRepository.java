package com.mediaportal.cms.podcast;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PodcastRepository extends JpaRepository<Podcast, UUID> {
}
