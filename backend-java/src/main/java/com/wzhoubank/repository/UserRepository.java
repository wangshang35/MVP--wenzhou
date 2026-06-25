package com.wzhoubank.repository;

import com.wzhoubank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserId(String userId);

    Optional<User> findByEmployeeNo(String employeeNo);

    @Query("SELECT u FROM User u WHERE u.userId = :userIdOrEmpNo OR u.employeeNo = :userIdOrEmpNo")
    Optional<User> findByUserIdOrEmployeeNo(@Param("userIdOrEmpNo") String userIdOrEmpNo);

    Page<User> findByStatus(User.UserStatus status, Pageable pageable);

    Page<User> findByOrgId(String orgId, Pageable pageable);

    Page<User> findByTeamId(String teamId, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.userName LIKE %:keyword% OR u.userId LIKE %:keyword% OR u.employeeNo LIKE %:keyword%")
    Page<User> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByUserId(String userId);

    boolean existsByEmployeeNo(String employeeNo);

    boolean existsByUserName(String userName);
}
