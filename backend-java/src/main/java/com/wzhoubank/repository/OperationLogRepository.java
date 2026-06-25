package com.wzhoubank.repository;

import com.wzhoubank.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    Page<OperationLog> findByUserId(String userId, Pageable pageable);

    Page<OperationLog> findByOperationType(String operationType, Pageable pageable);

    Page<OperationLog> findByOperationModule(String operationModule, Pageable pageable);

    Page<OperationLog> findByOperationTypeAndOperationModule(String operationType, String operationModule, Pageable pageable);

    Page<OperationLog> findByOperationStatus(OperationLog.OperationStatus operationStatus, Pageable pageable);

    @Query("SELECT o FROM OperationLog o WHERE o.operationStatus = 'failure'")
    Page<OperationLog> findErrorLogs(Pageable pageable);

    @Query("SELECT o.operationType, COUNT(o) FROM OperationLog o GROUP BY o.operationType")
    List<Object[]> countByOperationType();

    @Query("SELECT o.operationModule, COUNT(o) FROM OperationLog o GROUP BY o.operationModule ORDER BY COUNT(o) DESC")
    List<Object[]> countByOperationModule();

    @Query("SELECT o.operationStatus, COUNT(o) FROM OperationLog o GROUP BY o.operationStatus")
    List<Object[]> countByOperationStatus();

    @Query("SELECT DATE(o.createdAt), COUNT(o) FROM OperationLog o WHERE o.createdAt >= :startDate GROUP BY DATE(o.createdAt) ORDER BY DATE(o.createdAt)")
    List<Object[]> countByDate(@Param("startDate") LocalDateTime startDate);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT o FROM OperationLog o WHERE " +
            "(:userId IS NULL OR o.userId = :userId) AND " +
            "(:operationType IS NULL OR o.operationType = :operationType) AND " +
            "(:operationModule IS NULL OR o.operationModule = :operationModule) AND " +
            "(:operationStatus IS NULL OR o.operationStatus = :operationStatus) AND " +
            "(:startDate IS NULL OR o.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR o.createdAt <= :endDate)")
    Page<OperationLog> findByFilters(
            @Param("userId") String userId,
            @Param("operationType") String operationType,
            @Param("operationModule") String operationModule,
            @Param("operationStatus") OperationLog.OperationStatus operationStatus,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
