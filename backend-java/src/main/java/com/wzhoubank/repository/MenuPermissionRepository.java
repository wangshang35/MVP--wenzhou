package com.wzhoubank.repository;

import com.wzhoubank.entity.MenuPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuPermissionRepository extends JpaRepository<MenuPermission, Long> {

    List<MenuPermission> findByMenuId(Long menuId);

    List<MenuPermission> findByPermissionCode(String permissionCode);
}
