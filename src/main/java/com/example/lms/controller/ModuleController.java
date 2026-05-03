package com.example.lms.controller;

import com.example.lms.entity.Module;
import com.example.lms.entity.Course;
import com.example.lms.repository.ModuleRepository;
import com.example.lms.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/modules")
@CrossOrigin(origins = "http://localhost:3000")
public class ModuleController {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseRepository courseRepository;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Module>> getModulesByCourse(@PathVariable Long courseId) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (!course.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        List<Module> modules = moduleRepository.findByCourse(course.get());
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getModuleById(@PathVariable Long id) {
        Optional<Module> module = moduleRepository.findById(id);
        return module.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> createModule(@RequestBody Module module, Authentication authentication) {
        try {
            // Verify course exists and user has permission
            Optional<Course> courseOpt = courseRepository.findById(module.getCourse().getId());
            if (!courseOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Course not found");
            }
            
            User currentUser = (User) authentication.getPrincipal();
            Course course = courseOpt.get();
            
            // Check if user is the course creator or admin
            if (!course.getCreatedBy().getId().equals(currentUser.getId()) && 
                !currentUser.getRole().equals(User.Role.ADMIN)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            Module savedModule = moduleRepository.save(module);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedModule);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create module: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> updateModule(@PathVariable Long id, @RequestBody Module moduleDetails, Authentication authentication) {
        Optional<Module> moduleOpt = moduleRepository.findById(id);
        if (!moduleOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Module module = moduleOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user has permission (through course ownership)
        if (!module.getCourse().getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        module.setTitle(moduleDetails.getTitle());
        module.setDescription(moduleDetails.getDescription());
        module.setOrderNumber(moduleDetails.getOrderNumber());
        
        Module updatedModule = moduleRepository.save(module);
        return ResponseEntity.ok(updatedModule);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> deleteModule(@PathVariable Long id, Authentication authentication) {
        Optional<Module> moduleOpt = moduleRepository.findById(id);
        if (!moduleOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Module module = moduleOpt.get();
        User currentUser = (User) authentication.getPrincipal();
        
        // Check if user has permission (through course ownership)
        if (!module.getCourse().getCreatedBy().getId().equals(currentUser.getId()) && 
            !currentUser.getRole().equals(User.Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        moduleRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
