package com.wzhoubank.repository;

import com.wzhoubank.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleId(String roleId);

    Optional<Role> findByRoleCode(String roleCode);

    List<Role> findByParentId(Long parentId);

    List<Role> findByStatus(Role.RoleStatus status);

    Page<Role> findAll(Pageable pageable);

    boolean existsByRoleCode(String roleCode);
}
