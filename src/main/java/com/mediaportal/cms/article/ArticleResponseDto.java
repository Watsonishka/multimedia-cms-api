package com.mediaportal.cms.article;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ArticleResponseDto {

    private UUID id;

    private String header;

    private String text;

    private Set<String> authors = new HashSet<>();

    private Date publicationDate;
}
