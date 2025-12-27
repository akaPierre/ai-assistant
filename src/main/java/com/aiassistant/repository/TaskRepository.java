package com.aiassistant.repository;

import com.aiassistant.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(Task.TaskStatus status);  // ← Fixed: Task.TaskStatus
    List<Task> findByDueDateBeforeAndStatus(LocalDate date, Task.TaskStatus status);  // ← Fixed
    List<Task> findByStatusNot(Task.TaskStatus status);  // ← Fixed
}