package com.merge.merge_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.merge.merge_backend.entity.Article;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByDeleteFlgFalse();
    Article findByUrl(String url);
    List<Article> findByTitleContainingIgnoreCaseAndDeleteFlgFalse(String keyword);
    // AndはOrより先に結合されるため、DeleteFlgFalseはOrの両側に必要
    List<Article> findByDeleteFlgFalseAndTitleContainingIgnoreCaseOrDeleteFlgFalseAndRenderedBodyContainingIgnoreCase(String title, String body);
}