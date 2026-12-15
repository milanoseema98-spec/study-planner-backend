package com.studyplanner.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studyplanner.backend.model.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserEmailOrderByCompletedAscDueDateAsc(String email);

    Optional<Task> findByIdAndUserEmail(Long id, String email);
}