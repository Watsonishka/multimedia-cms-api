package com.mediaportal.cms.comment;

import java.util.UUID;

public record CommentTarget(

        ContentType contentType,

        UUID contentId,

        UUID podcastId
) {
    public static CommentTarget forContent(ContentType contentType, UUID contentId) {
        return new CommentTarget(contentType, contentId, null);
    }

    public static CommentTarget forEpisode(UUID podcastId, UUID episodeId) {
        return new CommentTarget(ContentType.EPISODE, episodeId, podcastId);
    }
}