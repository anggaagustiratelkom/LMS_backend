package com.example.lms.repository;

import com.example.lms.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByModule(Module module);
    Optional<Lesson> findByTitleAndModule(String title, Module module);
}
