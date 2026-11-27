
package com.example.taskmanager.service;

import com.example.taskmanager.dto.request.*;
import com.example.taskmanager.dto.response.TaskResponse;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.enums.Role;
import com.example.taskmanager.enums.TaskPriority;
import com.example.taskmanager.enums.TaskStatus;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Create a new task
    public TaskResponse createTask(
            CreateTaskRequest request,
            String email) {

        User creator = findUserByEmail(email);

        User assignedTo = null;

        if (request.assignedToId() != null) {
            assignedTo = findActiveUserById(request.assignedToId());
        }

        Task task = Task.builder()
                .title(request.title().trim())
                .description(request.description())
                .status(TaskStatus.TODO)
                .priority(request.priority() != null
                        ? request.priority()
                        : TaskPriority.MEDIUM)
                .dueDate(request.dueDate())
                .createdBy(creator)
                .assignedTo(assignedTo)
                .build();

        Task savedTask = taskRepository.save(task);

        return mapToResponse(savedTask);
    }

    // Get tasks visible to the logged-in user
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(String email) {

        User user = findUserByEmail(email);

        List<Task> tasks;

        if (user.getRole() == Role.ADMIN) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository
                    .findByCreatedByIdOrAssignedToId(
                            user.getId(),
                            user.getId()
                    );
        }

        return tasks.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get task by ID
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long taskId, String email) {

        User user = findUserByEmail(email);
        Task task = findTaskById(taskId);

        checkTaskAccess(task, user);

        return mapToResponse(task);
    }

    // Update task details
    public TaskResponse updateTask(
            Long taskId,
            UpdateTaskRequest request,
            String email) {

        User user = findUserByEmail(email);
        Task task = findTaskById(taskId);

        checkTaskAccess(task, user);

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPriority(request.priority() != null
                ? request.priority()
                : task.getPriority());
        task.setDueDate(request.dueDate());

        return mapToResponse(taskRepository.save(task));
    }

    // Delete task
    public void deleteTask(Long taskId, String email) {

        User user = findUserByEmail(email);
        Task task = findTaskById(taskId);

        if (user.getRole() != Role.ADMIN
                && !task.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException(
                    "Only the task creator or an admin can delete this task"
            );
        }

        taskRepository.delete(task);
    }

    // Update task status
    public TaskResponse updateTaskStatus(
            Long taskId,
            UpdateTaskStatusRequest request,
            String email) {

        User user = findUserByEmail(email);
        Task task = findTaskById(taskId);

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isAssignee = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(user.getId());

        if (!isAdmin && !isAssignee) {
            throw new AccessDeniedException(
                    "Only the assigned user or an admin can update task status"
            );
        }

        task.setStatus(request.status());

        return mapToResponse(taskRepository.save(task));
    }

    // Assign task to a user (admin only)
    public TaskResponse assignTask(
            Long taskId,
            AssignTaskRequest request) {

        Task task = findTaskById(taskId);
        User assignedUser = findActiveUserById(request.assignedToId());

        task.setAssignedTo(assignedUser);

        return mapToResponse(taskRepository.save(task));
    }

    // Check whether the user can access a task
    private void checkTaskAccess(Task task, User user) {

        boolean isAdmin = user.getRole() == Role.ADMIN;

        boolean isCreator = task.getCreatedBy()
                .getId().equals(user.getId());

        boolean isAssignee = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(user.getId());

        if (!isAdmin && !isCreator && !isAssignee) {
            throw new AccessDeniedException(
                    "You do not have permission to access this task"
            );
        }
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private User findActiveUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new IllegalArgumentException(
                    "Cannot assign a task to an inactive user"
            );
        }

        return user;
    }

    private Task findTaskById(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));
    }

    // Convert Task entity into response DTO
    private TaskResponse mapToResponse(Task task) {

        User creator = task.getCreatedBy();
        User assignee = task.getAssignedTo();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                creator.getId(),
                creator.getName(),
                assignee != null ? assignee.getId() : null,
                assignee != null ? assignee.getName() : null,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}

