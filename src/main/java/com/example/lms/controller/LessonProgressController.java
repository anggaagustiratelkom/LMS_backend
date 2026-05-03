package com.example.lms.controller;

import com.example.lms.entity.LessonProgress;
import com.example.lms.entity.Lesson;
import com.example.lms.entity.User;
import com.example.lms.repository.LessonProgressRepository;
import com.example.lms.repository.LessonRepository;
import com.example.lms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lesson-progress")
@CrossOrigin(origins = "http://localhost:3000")
public class LessonProgressController {

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LessonProgress>> getProgressByUser(@PathVariable Long userId, Authentication authentication) {
        // Users can only view their own progress unless they're admin/instructor viewing enrolled students
        User currentUser = (User) authentication.getPrincipal();
        if (!currentUser.getId().equals(userId) && 
            !currentUser.getRole().equals(User.Role.ADMIN) && 
            !currentUser.getRole().equals(User.Role.INSTRUCTOR)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        List<LessonProgress> progressList = lessonProgressRepository.findByUser(user.get());
        return ResponseEntity.ok(progressList);
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<LessonProgress>> getProgressByLesson(@PathVariable Long lessonId, Authentication authentication) {
        // Only instructors/admins can view lesson progress for all users
        User currentUser = (User) authentication.getPrincipal();
        if (!currentUser.getRole().equals(User.Role.ADMIN) && 
            !currentUser.getRole().equals(User.Role.INSTRUCTOR)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Optional<Lesson> lesson = lessonRepository.findById(lessonId);
        if (!lesson.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        List<LessonProgress> progressList = lessonProgressRepository.findByLesson(lesson.get());
        return ResponseEntity.ok(progressList);
    }

    @GetMapping("")
    public ResponseEntity<?> getUserProgressForLesson(
            @RequestParam Long userId,
            @RequestParam Long lessonId,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        
        // Users can only view their own progress
        if (!currentUser.getId().equals(userId) && 
            !currentUser.getRole().equals(User.Role.ADMIN) && 
            !currentUser.getRole().equals(User.Role.INSTRUCTOR)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Optional<LessonProgress> progress = lessonProgressRepository.findByUserAndLessonId(userId, lessonId);
        return progress.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("")
    public ResponseEntity<?> updateLessonProgress(@RequestBody LessonProgress progress, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        
        // Users can only update their own progress
        if (!progress.getUser().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Verify lesson exists
        Optional<Lesson> lesson = lessonRepository.findById(progress.getLesson().getId());
        if (!lesson.isPresent()) {
            return ResponseEntity.badRequest().body("Lesson not found");
        }
        
        progress.setLastAccessedAt(LocalDateTime.now());
        LessonProgress savedProgress = lessonProgressRepository.save(progress);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProgress);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLessonProgress(@PathVariable Long id, @RequestBody LessonProgress progressDetails, Authentication authentication) {
        Optional<LessonProgress> progressOpt = lessonProgressRepository.findById(id);
        if (!progressOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        LessonProgress progress = progressOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Users can only update their own progress
        if (!progress.getUser().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        progress.setCompleted(progressDetails.getCompleted());
        progress.setLastAccessedAt(LocalDateTime.now());
        
        LessonProgress updatedProgress = lessonProgressRepository.save(progress);
        return ResponseEntity.ok(updatedProgress);
    }
}
