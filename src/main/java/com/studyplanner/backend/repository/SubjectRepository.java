package com.studyplanner.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studyplanner.backend.model.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByUserEmailOrderByIdDesc(String email);

    Optional<Subject> findByIdAndUserEmail(Long id, String email);
}
