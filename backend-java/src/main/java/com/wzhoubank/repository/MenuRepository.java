package com.wzhoubank.repository;

import com.wzhoubank.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    Optional<Menu> findByMenuId(String menuId);

    Optional<Menu> findByMenuCode(String menuCode);

    List<Menu> findByParentId(String parentId);

    List<Menu> findByStatus(Menu.MenuStatus status);

    List<Menu> findByIdIn(List<Long> ids);

    List<Menu> findByParentIdIsNull();

    boolean existsByMenuCode(String menuCode);
}
