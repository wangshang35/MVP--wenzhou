package com.wzhoubank.repository;

import com.wzhoubank.entity.PoolOperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PoolOperationLogRepository extends JpaRepository<PoolOperationLog, Long> {

    List<PoolOperationLog> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<PoolOperationLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    List<PoolOperationLog> findByOperationTypeAndCreatedAtBetween(PoolOperationLog.OperationType type, LocalDateTime start, LocalDateTime end);

    @Query("SELECT l FROM PoolOperationLog l WHERE l.createdAt >= :since ORDER BY l.createdAt DESC")
    List<PoolOperationLog> findRecentLogs(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(l) FROM PoolOperationLog l WHERE l.operationType = :type AND l.createdAt >= :since")
    long countByTypeSince(@Param("type") PoolOperationLog.OperationType type, @Param("since") LocalDateTime since);

    @Query("SELECT l FROM PoolOperationLog l WHERE l.operationType = :type ORDER BY l.createdAt DESC")
    List<PoolOperationLog> findByTypeOrderByCreatedAtDesc(@Param("type") PoolOperationLog.OperationType type);

    @Query("SELECT COUNT(l) FROM PoolOperationLog l WHERE l.createdAt BETWEEN :start AND :end")
    long countBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT l.operationType, COUNT(l) FROM PoolOperationLog l WHERE l.createdAt >= :since GROUP BY l.operationType ORDER BY COUNT(l) DESC")
    List<Object[]> countGroupByTypeSince(@Param("since") LocalDateTime since);
}
