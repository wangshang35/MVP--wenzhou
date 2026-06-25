package com.wzhoubank.repository;

import com.wzhoubank.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    List<UserRole> findByRoleId(Long roleId);

    List<UserRole> findByRoleIdAndStatus(Long roleId, UserRole.UserRoleStatus status);

    List<UserRole> findByUserIdAndStatus(Long userId, UserRole.UserRoleStatus status);

    void deleteByUserIdAndRoleId(Long userId, Long roleId);
}
