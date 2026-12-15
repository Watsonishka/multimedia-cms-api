package com.mediaportal.cms;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArticleApiTest extends ApiTestSupport {

    private static final String ARTICLES = "/api/articles";
    private static final String HEADER = "Первый запуск PostgreSQL в Docker";
    private static final String TEXT =
            "Запустим PostgreSQL в контейнере и подключим к нему Spring Boot.";

    private static final String ARTICLE_BODY = """
            {
              "header": "%s",
              "text": "%s",
              "authors": ["Анна Смирнова", "Иван Петров"]
            }
            """.formatted(HEADER, TEXT);

    @Test
    void createsAndReadsArticle() throws Exception {
        JsonNode created = create(ARTICLES, ARTICLE_BODY);
        String id = idOf(created);

        assertArticle(created, id, HEADER, TEXT,
                Set.of("Анна Смирнова", "Иван Петров"));

        JsonNode fetched = request("GET", ARTICLES + "/" + id, null, 200);
        assertArticle(fetched, id, HEADER, TEXT,
                Set.of("Анна Смирнова", "Иван Петров"));
    }

    @Test
    void listsCreatedArticle() throws Exception {
        String id = idOf(create(ARTICLES, ARTICLE_BODY));

        JsonNode articles = request("GET", ARTICLES, null, 200);

        assertEquals(HEADER, findById(articles, id).path("header").asText());
    }

    @Test
    void updatesTextAndAuthors() throws Exception {
        String id = idOf(create(ARTICLES, ARTICLE_BODY));
        String path = ARTICLES + "/" + id;
        String newHeader = "Настройка PostgreSQL";
        String newText = "Добавим настройки подключения и запустим миграции Flyway.";
        String update = """
                {
                  "header": "%s",
                  "text": "%s",
                  "authors": ["Анна Смирнова"]
                }
                """.formatted(newHeader, newText);

        JsonNode updated = request("PUT", path, update, 200);
        assertArticle(updated, id, newHeader, newText, Set.of("Анна Смирнова"));

        JsonNode fetched = request("GET", path, null, 200);
        assertArticle(fetched, id, newHeader, newText, Set.of("Анна Смирнова"));
    }

    @Test
    void deletesArticle() throws Exception {
        String path = ARTICLES + "/" + idOf(create(ARTICLES, ARTICLE_BODY));

        request("DELETE", path, null, 204);

        assertNotFound(request("GET", path, null, 404));
    }

    @Test
    void rejectsArticleWithoutAuthors() throws Exception {
        String body = """
                {
                  "header": "%s",
                  "text": "%s",
                  "authors": []
                }
                """.formatted(HEADER, TEXT);

        assertValidationError(request("POST", ARTICLES, body, 400), "authors");
    }

    @Test
    void returnsNotFoundForMissingArticle() throws Exception {
        assertNotFound(request("GET", ARTICLES + "/" + UUID.randomUUID(), null, 404));
    }

    private void assertArticle(JsonNode article, String id, String header,
                               String text, Set<String> expectedAuthors) {
        assertEquals(id, idOf(article));
        assertEquals(header, article.path("header").asText());
        assertEquals(text, article.path("text").asText());
        assertTrue(article.hasNonNull("publicationDate"));

        JsonNode authors = article.path("authors");
        assertTrue(authors.isArray());
        assertEquals(expectedAuthors.size(), authors.size());
        Set<String> actualAuthors = new HashSet<>();
        authors.forEach(author -> actualAuthors.add(author.asText()));
        assertEquals(expectedAuthors, actualAuthors);
    }
}