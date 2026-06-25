package com.wzhoubank.repository;

import com.wzhoubank.entity.Visit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {

    Page<Visit> findByCustomerId(Long customerId, Pageable pageable);

    Page<Visit> findByManagerId(String managerId, Pageable pageable);

    Optional<Visit> findByVisitNo(String visitNo);

    List<Visit> findByCustomerIdOrderByVisitTimeDesc(Long customerId, Pageable pageable);

    @Query("SELECT v FROM Visit v WHERE v.customerId = :customerId " +
           "AND (:status IS NULL OR v.status = :status) " +
           "AND (:visitType IS NULL OR v.visitType = :visitType) " +
           "AND (:startDate IS NULL OR v.visitDate >= :startDate) " +
           "AND (:endDate IS NULL OR v.visitDate <= :endDate)")
    Page<Visit> findByCustomerIdWithFilters(
            @Param("customerId") Long customerId,
            @Param("status") Visit.VisitStatus status,
            @Param("visitType") Visit.VisitType visitType,
            @Param("startDate") java.time.LocalDate startDate,
            @Param("endDate") java.time.LocalDate endDate,
            Pageable pageable);
}
