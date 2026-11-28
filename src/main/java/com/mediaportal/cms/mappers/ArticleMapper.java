package com.mediaportal.cms.mappers;

import com.mediaportal.cms.dtos.ArticleRequestDto;
import com.mediaportal.cms.dtos.ArticleResponseDto;
import com.mediaportal.cms.models.Article;
import org.springframework.stereotype.Component;

@Component
public class ArticleMapper {

    public Article toEntity(ArticleRequestDto dto) {
        Article article = new Article();
        updateEntity(article, dto);
        return article;
    }

    public void updateEntity(Article existing, ArticleRequestDto dto) {
        existing.setHeader(dto.getHeader());
        existing.setText(dto.getText());
        existing.setAuthors(dto.getAuthors());
    }

    public ArticleResponseDto toResponseDto(Article article) {
        return new ArticleResponseDto(
                article.getId(),
                article.getHeader(),
                article.getText(),
                article.getAuthors(),
                article.getPublicationDate()
        );
    }
}
