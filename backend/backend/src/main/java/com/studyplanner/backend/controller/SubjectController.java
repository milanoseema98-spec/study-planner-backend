package com.studyplanner.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.studyplanner.backend.model.Subject;
import com.studyplanner.backend.model.User;
import com.studyplanner.backend.repository.SubjectRepository;
import com.studyplanner.backend.repository.userRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectRepository subjectRepository;
    private final userRepository userRepository;

    public SubjectController(SubjectRepository subjectRepository, userRepository userRepository) {
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Subject> getMySubjects(Authentication authentication) {
        return subjectRepository.findByUserEmailOrderByIdDesc(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<?> addSubject(@Valid @RequestBody Subject request,
                                        Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not found"));
        }

        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setDescription(request.getDescription());
        subject.setUser(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(subjectRepository.save(subject));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSubject(@PathVariable Long id,
                                           @Valid @RequestBody Subject request,
                                           Authentication authentication) {
        Subject subject = subjectRepository
                .findByIdAndUserEmail(id, authentication.getName()).orElse(null);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Subject not found"));
        }

        subject.setName(request.getName());
        subject.setDescription(request.getDescription());

        return ResponseEntity.ok(subjectRepository.save(subject));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteSubject(@PathVariable Long id,
                                                             Authentication authentication) {
        Subject subject = subjectRepository
                .findByIdAndUserEmail(id, authentication.getName()).orElse(null);
        if (subject == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Subject not found"));
        }

        subjectRepository.delete(subject);
        return ResponseEntity.ok(Map.of("message", "Subject deleted"));
    }
}