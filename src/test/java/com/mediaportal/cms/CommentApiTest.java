package com.mediaportal.cms;

import com.mediaportal.cms.comment.Comment;
import com.mediaportal.cms.comment.ContentType;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.databind.JsonNode;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@TestPropertySource(properties = {
        "spring.mongodb.uri=mongodb://127.0.0.1:27018/multimedia_cms_comments_test"
})
class CommentApiTest extends ApiTestSupport {

    private static final String ARTICLE_BODY = """
            {
              "header": "Статья для проверки комментариев",
              "text": "Текст тестовой статьи.",
              "authors": ["Анна Смирнова"]
            }
            """;

    private static final String VIDEO_BODY = """
            {
              "header": "Видео для проверки комментариев",
              "url": "https://example.com/videos/comments.mp4",
              "duration": "PT5M"
            }
            """;

    private static final String COMMENT_BODY = """
            {"author":"Мария Иванова","text":"Исходный комментарий"}
            """;

    private static final String REPLY_BODY = """
            {"author":"Анна Смирнова","text":"Первый ответ"}
            """;

    private static final String NESTED_REPLY_BODY = """
            {"author":"Мария Иванова","text":"Ответ второго уровня"}
            """;

    @Autowired
    private MongoTemplate mongoTemplate;

    private final Set<String> createdContentIds = new HashSet<>();

    @ParameterizedTest(name = "Дерево комментариев для {1}")
    @CsvSource({
            "articles, ARTICLE",
            "videos, VIDEO",
            "podcasts, PODCAST",
            "episodes, EPISODE"
    })
    void createsReadsEditsAndSoftDeletesTree(
            String resource, ContentType expectedType
    ) throws Exception {
        String contentId;
        String collection;

        if (expectedType == ContentType.EPISODE) {
            TestEpisode episode = createPodcastWithEpisode();
            contentId = episode.episodeId();
            collection = episodeCommentsPath(episode.podcastId(), contentId);
        } else {
            contentId = createContent(resource);
            collection = commentsPath(resource, contentId);
        }

        JsonNode emptyTree = request("GET", collection, null, 200);
        assertTrue(emptyTree.isArray());
        assertEquals(0, emptyTree.size());

        JsonNode root = request("POST", collection, COMMENT_BODY, 201);
        String rootId = commentId(root);
        String rootPath = collection + "/" + rootId;

        assertEquals(expectedType.name(), root.path("contentType").asText());
        assertEquals(contentId, root.path("contentId").asText());
        assertVisibleMessage(root, "Исходный комментарий");
        assertTrue(root.hasNonNull("createdAt"));

        JsonNode reply = request("POST", rootPath + "/replies", REPLY_BODY, 201);
        String replyId = commentId(reply);
        String replyPath = collection + "/" + replyId;
        assertVisibleMessage(reply, "Первый ответ");

        JsonNode nestedReply = request(
                "POST", replyPath + "/replies", NESTED_REPLY_BODY, 201);
        String nestedReplyId = commentId(nestedReply);
        assertVisibleMessage(nestedReply, "Ответ второго уровня");

        JsonNode tree = request("GET", collection, null, 200);
        assertEquals(1, tree.size());

        JsonNode storedRoot = findById(tree, rootId);
        JsonNode storedReply = findById(storedRoot.path("replies"), replyId);
        JsonNode storedNestedReply = findById(storedReply.path("replies"), nestedReplyId);

        assertEquals(expectedType.name(), storedRoot.path("contentType").asText());
        assertEquals(contentId, storedRoot.path("contentId").asText());
        assertVisibleMessage(storedRoot, "Исходный комментарий");
        assertVisibleMessage(storedReply, "Первый ответ");
        assertVisibleMessage(storedNestedReply, "Ответ второго уровня");

        assertNull(request("PATCH", rootPath,
                "{\"text\":\"Исправленный комментарий\"}", 204));
        assertNull(request("PATCH", replyPath,
                "{\"text\":\"Исправленный ответ\"}", 204));

        JsonNode editedRoot = findById(request("GET", collection, null, 200), rootId);
        JsonNode editedReply = findById(editedRoot.path("replies"), replyId);

        assertVisibleMessage(editedRoot, "Исправленный комментарий");
        assertVisibleMessage(editedReply, "Исправленный ответ");
        assertEquals(storedRoot.path("author"), editedRoot.path("author"));
        assertEquals(storedReply.path("author"), editedReply.path("author"));
        assertEquals(storedRoot.path("createdAt"), editedRoot.path("createdAt"));
        assertEquals(storedReply.path("createdAt"), editedReply.path("createdAt"));
        assertEquals(storedNestedReply,
                findById(editedReply.path("replies"), nestedReplyId));

        assertNull(request("DELETE", replyPath, null, 204));
        assertNull(request("DELETE", rootPath, null, 204));
        assertNull(request("DELETE", rootPath, null, 204));

        assertDeletedMessageCannotBeEdited(replyPath);
        assertDeletedMessageCannotBeEdited(rootPath);

        JsonNode deletedRoot = findById(request("GET", collection, null, 200), rootId);
        JsonNode deletedReply = findById(deletedRoot.path("replies"), replyId);
        JsonNode survivingReply = findById(deletedReply.path("replies"), nestedReplyId);

        assertDeletedMessage(deletedRoot);
        assertDeletedMessage(deletedReply);
        assertEquals(storedNestedReply, survivingReply);
    }

    @Test
    void rejectsBlankTextWhenCreatingReplyingAndEditing() throws Exception {
        String collection = commentsPath("articles", createContent("articles"));
        String invalidComment = """
                {"author":"Мария Иванова","text":"   "}
                """;

        assertValidationError(
                request("POST", collection, invalidComment, 400), "text");
        assertEquals(0, request("GET", collection, null, 200).size());

        String rootId = commentId(request("POST", collection, COMMENT_BODY, 201));
        String rootPath = collection + "/" + rootId;

        assertValidationError(
                request("POST", rootPath + "/replies", invalidComment, 400), "text");
        assertValidationError(
                request("PATCH", rootPath, "{\"text\":\"   \"}", 400), "text");

        JsonNode storedRoot = findById(request("GET", collection, null, 200), rootId);
        assertVisibleMessage(storedRoot, "Исходный комментарий");
        assertEquals(0, storedRoot.path("replies").size());
    }

    @Test
    void returnsNotFoundForMissingContentAndUnknownComment() throws Exception {
        String missingArticle = commentsPath("articles", UUID.randomUUID().toString());

        assertNotFound(request("GET", missingArticle, null, 404));
        assertNotFound(request("POST", missingArticle, COMMENT_BODY, 404));

        String videoComments = commentsPath("videos", createContent("videos"));
        assertWrongAddress(videoComments + "/" + UUID.randomUUID());
    }

    @Test
    void rejectsChangesThroughAnotherMaterial() throws Exception {
        String videoComments = commentsPath("videos", createContent("videos"));
        String otherVideoComments = commentsPath("videos", createContent("videos"));
        String podcastComments = commentsPath("podcasts", createContent("podcasts"));
        String rootId = commentId(request("POST", videoComments, COMMENT_BODY, 201));

        assertWrongAddress(otherVideoComments + "/" + rootId);
        assertWrongAddress(podcastComments + "/" + rootId);

        assertEquals(0, request("GET", otherVideoComments, null, 200).size());
        assertEquals(0, request("GET", podcastComments, null, 200).size());

        JsonNode root = findById(request("GET", videoComments, null, 200), rootId);
        assertVisibleMessage(root, "Исходный комментарий");
        assertEquals(0, root.path("replies").size());
    }

    @Test
    void keepsEpisodeCommentsSeparateAndRejectsWrongPodcast() throws Exception {
        TestEpisode episode = createPodcastWithEpisode();
        String otherPodcastId = createContent("podcasts");

        String episodesPath = PODCASTS + "/" + episode.podcastId() + "/episodes";
        String siblingEpisodeId = idOf(create(episodesPath, SECOND_EPISODE));
        createdContentIds.add(siblingEpisodeId);

        String correctPath = episodeCommentsPath(episode.podcastId(), episode.episodeId());
        String wrongPodcastPath = episodeCommentsPath(otherPodcastId, episode.episodeId());
        String siblingPath = episodeCommentsPath(episode.podcastId(), siblingEpisodeId);
        String podcastPath = commentsPath("podcasts", episode.podcastId());

        JsonNode root = request("POST", correctPath, COMMENT_BODY, 201);
        String rootId = commentId(root);

        assertEquals("EPISODE", root.path("contentType").asText());
        assertEquals(episode.episodeId(), root.path("contentId").asText());

        assertNotFound(request("GET", wrongPodcastPath, null, 404));
        assertNotFound(request("POST", wrongPodcastPath, COMMENT_BODY, 404));
        assertWrongAddress(wrongPodcastPath + "/" + rootId);
        assertWrongAddress(siblingPath + "/" + rootId);

        assertEquals(0, request("GET", siblingPath, null, 200).size());
        assertEquals(0, request("GET", podcastPath, null, 200).size());

        JsonNode stored = findById(request("GET", correctPath, null, 200), rootId);
        assertVisibleMessage(stored, "Исходный комментарий");
        assertEquals(0, stored.path("replies").size());
    }

    @Test
    void readsPreviouslyStoredCommentWithStringContentType() throws Exception {
        String articleId = createContent("articles");
        String collection = commentsPath("articles", articleId);
        ObjectId oldCommentId = new ObjectId();

        Document oldComment = new Document("_id", oldCommentId)
                .append("contentType", "ARTICLE")
                .append("contentId", articleId)
                .append("author", "Анна Смирнова")
                .append("text", "Комментарий из старой версии")
                .append("createdAt", new Date());

        mongoTemplate.getCollection("comments").insertOne(oldComment);

        String id = oldCommentId.toHexString();
        JsonNode comment = findById(request("GET", collection, null, 200), id);

        assertEquals("ARTICLE", comment.path("contentType").asText());
        assertEquals(articleId, comment.path("contentId").asText());
        assertVisibleMessage(comment, "Комментарий из старой версии");
        assertTrue(comment.path("replies").isArray());
        assertEquals(0, comment.path("replies").size());

        assertNull(request("PATCH", collection + "/" + id,
                "{\"text\":\"Обновлённый старый комментарий\"}", 204));

        JsonNode updated = findById(request("GET", collection, null, 200), id);
        assertVisibleMessage(updated, "Обновлённый старый комментарий");
    }

    @AfterEach
    void removeMongoCommentsCreatedByTest() {
        if (!createdContentIds.isEmpty()) {
            Query query = Query.query(Criteria.where("contentId").in(createdContentIds));
            mongoTemplate.remove(query, Comment.class);
        }
    }

    private String createContent(String resource) throws Exception {
        String body = switch (resource) {
            case "articles" -> ARTICLE_BODY;
            case "videos" -> VIDEO_BODY;
            case "podcasts" -> PODCAST_BODY;
            default -> throw new IllegalArgumentException("Неизвестный ресурс: " + resource);
        };

        String id = idOf(create("/api/" + resource, body));
        createdContentIds.add(id);
        return id;
    }

    private TestEpisode createPodcastWithEpisode() throws Exception {
        JsonNode podcast = create(PODCASTS, PODCAST_BODY);
        String podcastId = idOf(podcast);
        String episodeId = idOf(podcast.path("episodes").get(0));

        createdContentIds.add(podcastId);
        createdContentIds.add(episodeId);
        return new TestEpisode(podcastId, episodeId);
    }

    private String commentsPath(String resource, String contentId) {
        return "/api/" + resource + "/" + contentId + "/comments";
    }

    private String episodeCommentsPath(String podcastId, String episodeId) {
        return PODCASTS + "/" + podcastId + "/episodes/" + episodeId + "/comments";
    }

    private String commentId(JsonNode node) {
        String id = node.path("id").asText();
        assertFalse(id.isBlank(), () -> "В ответе нет ID: " + node);
        return id;
    }

    private void assertVisibleMessage(JsonNode message, String expectedText) {
        assertEquals(expectedText, message.path("text").asText());
        assertTrue(message.path("deleted").isBoolean());
        assertFalse(message.path("deleted").asBoolean());
    }

    private void assertDeletedMessage(JsonNode message) {
        assertEquals("Комментарий удалён", message.path("text").asText());
        assertTrue(message.path("deleted").isBoolean());
        assertTrue(message.path("deleted").asBoolean());
    }

    private void assertDeletedMessageCannotBeEdited(String path) throws Exception {
        JsonNode error = request("PATCH", path,
                "{\"text\":\"Попытка изменить удалённое сообщение\"}", 409);
        assertEquals("COMMENT_DELETED", error.path("code").asText());
    }

    private void assertWrongAddress(String path) throws Exception {
        assertNotFound(request("POST", path + "/replies", REPLY_BODY, 404));
        assertNotFound(request("PATCH", path, "{\"text\":\"Чужой комментарий\"}", 404));
        assertNotFound(request("DELETE", path, null, 404));
    }

    private record TestEpisode(String podcastId, String episodeId) {
    }
}