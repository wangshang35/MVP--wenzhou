package com.wzhoubank.repository;

import com.wzhoubank.entity.Trajectory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrajectoryRepository extends JpaRepository<Trajectory, Long> {

    @Query("SELECT t FROM Trajectory t WHERE t.managerId = :managerId AND t.reportTime BETWEEN :start AND :end ORDER BY t.reportTime ASC")
    List<Trajectory> findByManagerIdAndReportTimeBetween(@Param("managerId") String managerId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Trajectory t WHERE t.managerId IN :managerIds AND t.reportTime BETWEEN :start AND :end ORDER BY t.reportTime ASC")
    List<Trajectory> findByManagerIdsAndReportTimeBetween(@Param("managerIds") List<String> managerIds, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Trajectory t WHERE t.managerId = :managerId AND t.reportTime = (SELECT MAX(t2.reportTime) FROM Trajectory t2 WHERE t2.managerId = :managerId)")
    List<Trajectory> findLatestByManagerId(@Param("managerId") String managerId);

    List<Trajectory> findByIsAnomalyTrue();
}
