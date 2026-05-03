package com.example.lms.controller;

import com.example.lms.entity.Lesson;
import com.example.lms.entity.Module;
import com.example.lms.repository.LessonRepository;
import com.example.lms.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lessons")
@CrossOrigin(origins = "http://localhost:3000")
public class LessonController {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<Lesson>> getLessonsByModule(@PathVariable Long moduleId) {
        Optional<Module> module = moduleRepository.findById(moduleId);
        if (!module.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Lesson> lessons = lessonRepository.findByModule(module.get());
        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLessonById(@PathVariable Long id) {
        Optional<Lesson> lesson = lessonRepository.findById(id);
        return lesson.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> createLesson(@RequestBody Lesson lesson, Authentication authentication) {
        try {
            // Verify module exists and user has permission
            Optional<Module> moduleOpt = moduleRepository.findById(lesson.getModule().getId());
            if (!moduleOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Module not found");
            }
            
            User currentUser = (User) authentication.getPrincipal();
            Module module = moduleOpt.get();
            
            // Check if user has permission (through course ownership)
            if (!module.getCourse().getCreatedBy().getId().equals(currentUser.getId()) && 
                !currentUser.getRole().equals(User.Role.ADMIN)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            Lesson savedLesson = lessonRepository.save(lesson);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedLesson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create lesson: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> updateLesson(@PathVariable Long id, @RequestBody Lesson lessonDetails, Authentication authentication) {
        Optional<Lesson> lessonOpt = lessonRepository.findById(id);
        if (!lessonOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Lesson lesson = lessonOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user has permission (through course ownership)
        if (!lesson.getModule().getCourse().getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        lesson.setTitle(lessonDetails.getTitle());
        lesson.setContent(lessonDetails.getContent());
        lesson.setOrderNumber(lessonDetails.getOrderNumber());
        lesson.setVideoUrl(lessonDetails.getVideoUrl());
        
        Lesson updatedLesson = lessonRepository.save(lesson);
        return ResponseEntity.ok(updatedLesson);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> deleteLesson(@PathVariable Long id, Authentication authentication) {
        Optional<Lesson> lessonOpt = lessonRepository.findById(id);
        if (!lessonOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Lesson lesson = lessonOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user has permission (through course ownership)
        if (!lesson.getModule().getCourse().getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        lessonRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
