package com.aiassistant.service;

import com.aiassistant.entity.Task;
import com.aiassistant.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getOpenTasks() {
        return taskRepository.findByStatusNot(Task.TaskStatus.DONE);
    }

    public List<Task> getOverdueTasks() { return taskRepository.findByDueDateBeforeAndStatus(LocalDate.now(), Task.TaskStatus.OPEN); }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Task createTask(String title, String description, LocalDate dueDate) {
        Task task = new Task(title, description, dueDate);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return taskRepository.save(task);
    }

    public Optional<Task> updateTask(Long id, String title, String description,
                                     Task.TaskStatus status, LocalDate dueDate) {
        return taskRepository.findById(id).map(existing -> {
            existing.setTitle(title);
            existing.setDescription(description);
            existing.setStatus(status);
            existing.setDueDate(dueDate);
            existing.setUpdatedAt(Instant.now());
            return taskRepository.save(existing);
        });
    }

    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }
}