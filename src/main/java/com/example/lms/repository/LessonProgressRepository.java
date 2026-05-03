package com.example.lms.repository;

import com.example.lms.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    List<LessonProgress> findByUser(User user);
    List<LessonProgress> findByLesson(Lesson lesson);
    Optional<LessonProgress> findByUserAndLesson(User user, Lesson lesson);
    Optional<LessonProgress> findByUserAndLessonId(Long userId, Long lessonId);
}
