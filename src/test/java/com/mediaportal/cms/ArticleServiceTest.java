package com.mediaportal.cms;

import com.mediaportal.cms.article.ArticleRequestDto;
import com.mediaportal.cms.article.ArticleMapper;
import com.mediaportal.cms.article.Article;
import com.mediaportal.cms.article.ArticleRepository;
import com.mediaportal.cms.article.ArticleService;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class ArticleServiceTest {

    @Test
    void setsPublicationDateBeforeSavingArticle() {
        ArticleRepository repository = mock(ArticleRepository.class);
        ArticleService service = new ArticleService(repository, new ArticleMapper());

        when(repository.save(any(Article.class))).thenAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            assertNotNull(article.getPublicationDate());
            return article;
        });

        ArticleRequestDto dto = new ArticleRequestDto();
        dto.setHeader("Первый запуск PostgreSQL в Docker");
        dto.setText("Запустим PostgreSQL и подключим к нему Spring Boot.");
        dto.setAuthors(Set.of("Анна Смирнова"));

        assertNotNull(service.create(dto).getPublicationDate());
        verify(repository).save(any(Article.class));
    }
}