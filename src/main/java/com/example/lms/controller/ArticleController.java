package com.example.lms.controller;

import com.example.lms.entity.Article;
import com.example.lms.entity.User;
import com.example.lms.repository.ArticleRepository;
import com.example.lms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "http://localhost:3000")
public class ArticleController {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("")
    public ResponseEntity<List<Article>> getAllArticles() {
        List<Article> articles = articleRepository.findAll();
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getArticleById(@PathVariable Long id) {
        Optional<Article> article = articleRepository.findById(id);
        return article.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createArticle(@RequestBody Article article, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            article.setCreatedBy(currentUser);
            Article savedArticle = articleRepository.save(article);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedArticle);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create article: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateArticle(@PathVariable Long id, @RequestBody Article articleDetails, Authentication authentication) {
        Optional<Article> articleOpt = articleRepository.findById(id);
        if (!articleOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Article article = articleOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user is the creator or admin
        if (!article.getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        article.setTitle(articleDetails.getTitle());
        article.setContent(articleDetails.getContent());
        
        Article updatedArticle = articleRepository.save(article);
        return ResponseEntity.ok(updatedArticle);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteArticle(@PathVariable Long id, Authentication authentication) {
        Optional<Article> articleOpt = articleRepository.findById(id);
        if (!articleOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Article article = articleOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user is the creator or admin
        if (!article.getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        articleRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Article>> getArticlesByUser(@PathVariable Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Article> articles = articleRepository.findByCreatedBy(user.get());
        return ResponseEntity.ok(articles);
    }
}
