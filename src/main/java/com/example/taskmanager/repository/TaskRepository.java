
package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.enums.TaskStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByAssignedToId(Long userId);

    List<Task> findByCreatedById(Long userId);

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByCreatedByIdOrAssignedToId(
            Long createdById,
            Long assignedToId
    );

    Optional<Task> findByIdAndCreatedByIdOrIdAndAssignedToId(
            Long id1,
            Long createdById,
            Long id2,
            Long assignedToId
    );

    boolean existsByIdAndCreatedById(Long id, Long createdById);

}
