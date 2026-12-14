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

import com.studyplanner.backend.dto.TaskRequest;
import com.studyplanner.backend.model.Subject;
import com.studyplanner.backend.model.Task;
import com.studyplanner.backend.model.User;
import com.studyplanner.backend.repository.SubjectRepository;
import com.studyplanner.backend.repository.TaskRepository;
import com.studyplanner.backend.repository.userRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final SubjectRepository subjectRepository;
    private final userRepository userRepository;

    public TaskController(TaskRepository taskRepository,
                          SubjectRepository subjectRepository,
                          userRepository userRepository) {
        this.taskRepository = taskRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Task> getMyTasks(Authentication authentication) {
        return taskRepository.findByUserEmailOrderByCompletedAscDueDateAsc(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<?> addTask(@Valid @RequestBody TaskRequest request,
                                     Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        Subject subject = subjectRepository
                .findByIdAndUserEmail(request.getSubjectId(), authentication.getName()).orElse(null);

        if (user == null || subject == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Subject not found"));
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDueDate(request.getDueDate());
        task.setSubject(subject);
        task.setUser(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(taskRepository.save(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id,
                                        @Valid @RequestBody TaskRequest request,
                                        Authentication authentication) {
        Task task = taskRepository.findByIdAndUserEmail(id, authentication.getName()).orElse(null);
        Subject subject = subjectRepository
                .findByIdAndUserEmail(request.getSubjectId(), authentication.getName()).orElse(null);

        if (task == null || subject == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Task or subject not found"));
        }

        task.setTitle(request.getTitle());
        task.setDueDate(request.getDueDate());
        task.setSubject(subject);

        return ResponseEntity.ok(taskRepository.save(task));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleTask(@PathVariable Long id, Authentication authentication) {
        Task task = taskRepository.findByIdAndUserEmail(id, authentication.getName()).orElse(null);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Task not found"));
        }

        task.setCompleted(!task.isCompleted());
        return ResponseEntity.ok(taskRepository.save(task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTask(@PathVariable Long id,
                                                          Authentication authentication) {
        Task task = taskRepository.findByIdAndUserEmail(id, authentication.getName()).orElse(null);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Task not found"));
        }

        taskRepository.delete(task);
        return ResponseEntity.ok(Map.of("message", "Task deleted"));
    }
}