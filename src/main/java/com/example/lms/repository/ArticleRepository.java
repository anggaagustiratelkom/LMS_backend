package com.example.lms.repository;

import com.example.lms.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByCreatedBy(User user);
    Optional<Article> findByTitle(String title);
}
