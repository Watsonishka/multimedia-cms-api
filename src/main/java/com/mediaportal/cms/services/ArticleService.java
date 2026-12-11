package com.mediaportal.cms.services;

import com.mediaportal.cms.dtos.ArticleRequestDto;
import com.mediaportal.cms.dtos.ArticleResponseDto;
import com.mediaportal.cms.mappers.ArticleMapper;
import com.mediaportal.cms.models.Article;
import com.mediaportal.cms.repositories.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.mediaportal.cms.exceptions.ResourceNotFoundException;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;

    public ArticleResponseDto create(ArticleRequestDto dto) {
        Article article = articleMapper.toEntity(dto);
        article.setPublicationDate(new Date());
        return articleMapper.toResponseDto(articleRepository.save(article));
    }

    public List<ArticleResponseDto> getAll() {
        return articleRepository.findAll().stream()
                .map(articleMapper::toResponseDto)
                .toList();
    }

    public ArticleResponseDto getById(UUID id) {
        return articleMapper.toResponseDto(findEntityById(id));
    }

    public ArticleResponseDto update(UUID id, ArticleRequestDto dto) {
        Article existing = findEntityById(id);
        articleMapper.updateEntity(existing, dto);
        return articleMapper.toResponseDto(articleRepository.save(existing));
    }

    public void delete(UUID id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Статья не найдена: " + id);
        }
        articleRepository.deleteById(id);
    }

    private Article findEntityById(UUID id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Статья не найдена: " + id));
    }
}
