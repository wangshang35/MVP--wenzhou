package com.wzhoubank.service.impl;

import com.wzhoubank.dto.request.TaskCreateRequest;
import com.wzhoubank.dto.response.ApiResponse;
import com.wzhoubank.dto.response.PageResponse;
import com.wzhoubank.entity.Task;
import com.wzhoubank.exception.ResourceNotFoundException;
import com.wzhoubank.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public ApiResponse<PageResponse<Map<String, Object>>> getTasks(int page, int pageSize, String status, String assigneeId) {
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Task> taskPage;

        if (assigneeId != null && !assigneeId.isEmpty()) {
            taskPage = taskRepository.findByAssigneeId(assigneeId, pageable);
        } else if (status != null && !status.isEmpty()) {
            taskPage = taskRepository.findByStatus(Task.TaskStatus.valueOf(status), pageable);
        } else {
            taskPage = taskRepository.findAll(pageable);
        }

        List<Map<String, Object>> items = taskPage.getContent().stream().map(this::toTaskMap).toList();
        PageResponse<Map<String, Object>> pageResponse = PageResponse.of(items, taskPage.getTotalElements(), page, pageSize);
        return ApiResponse.success(pageResponse);
    }

    public ApiResponse<Map<String, Object>> getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在: " + id));
        return ApiResponse.success(toTaskMap(task));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createTask(TaskCreateRequest request, String currentUserId) {
        String taskNo = "TSK" + System.currentTimeMillis();

        Task task = new Task();
        task.setTaskNo(taskNo);
        task.setTaskTitle(request.getTaskTitle());
        task.setTaskDesc(request.getTaskDesc());
        task.setTaskType(request.getTaskType());
        if (request.getPriority() != null) task.setPriority(Task.TaskPriority.valueOf(request.getPriority()));
        task.setAssigneeId(request.getAssigneeId());
        task.setAssignerId(currentUserId);
        if (request.getDueDate() != null) task.setDueDate(LocalDateTime.parse(request.getDueDate()));

        task = taskRepository.save(task);
        log.info("Task created: {}", task.getTaskNo());
        return ApiResponse.created(toTaskMap(task));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateTask(Long id, TaskCreateRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在: " + id));

        if (request.getTaskTitle() != null) task.setTaskTitle(request.getTaskTitle());
        if (request.getTaskDesc() != null) task.setTaskDesc(request.getTaskDesc());
        if (request.getPriority() != null) task.setPriority(Task.TaskPriority.valueOf(request.getPriority()));
        if (request.getDueDate() != null) task.setDueDate(LocalDateTime.parse(request.getDueDate()));

        task = taskRepository.save(task);
        return ApiResponse.success(toTaskMap(task));
    }

    @Transactional
    public ApiResponse<Map<String, Object>> updateTaskStatus(Long id, String status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在: " + id));

        task.setStatus(Task.TaskStatus.valueOf(status));
        if ("completed".equals(status)) {
            task.setCompletedAt(LocalDateTime.now());
        }

        task = taskRepository.save(task);
        return ApiResponse.success(toTaskMap(task));
    }

    @Transactional
    public ApiResponse<Void> deleteTask(Long id) {
        taskRepository.deleteById(id);
        return ApiResponse.success("删除成功", null);
    }

    private Map<String, Object> toTaskMap(Task t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("taskNo", t.getTaskNo());
        map.put("taskTitle", t.getTaskTitle());
        map.put("taskDesc", t.getTaskDesc());
        map.put("taskType", t.getTaskType());
        map.put("priority", t.getPriority());
        map.put("status", t.getStatus());
        map.put("assigneeId", t.getAssigneeId());
        map.put("assignerId", t.getAssignerId());
        map.put("dueDate", t.getDueDate());
        map.put("completedAt", t.getCompletedAt());
        map.put("createdAt", t.getCreatedAt());
        return map;
    }
}
