package com.wzhoubank.repository;

import com.wzhoubank.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByAssigneeId(String assigneeId, Pageable pageable);

    Page<Task> findByStatus(Task.TaskStatus status, Pageable pageable);

    Optional<Task> findByTaskNo(String taskNo);
}
