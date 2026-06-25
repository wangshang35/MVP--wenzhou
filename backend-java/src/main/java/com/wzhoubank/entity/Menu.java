package com.wzhoubank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sys_menus")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "menu_id", nullable = false, unique = true, length = 50)
    private String menuId;

    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    @Column(name = "menu_code", nullable = false, unique = true, length = 100)
    private String menuCode;

    @Column(name = "parent_id", length = 50)
    private String parentId;

    @Column(name = "level")
    private Integer level = 1;

    @Column(name = "path", length = 500)
    private String path;

    @Column(name = "component", length = 200)
    private String component;

    @Column(name = "redirect", length = 500)
    private String redirect;

    @Enumerated(EnumType.STRING)
    @Column(name = "menu_type", length = 15)
    private MenuType menuType = MenuType.menu;

    @Column(name = "icon", length = 100)
    private String icon;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_external")
    private Boolean isExternal = false;

    @Column(name = "is_cache")
    private Boolean isCache = false;

    @Column(name = "is_hidden")
    private Boolean isHidden = false;

    @Column(name = "is_always_show")
    private Boolean isAlwaysShow = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private MenuStatus status = MenuStatus.active;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum MenuType { directory, menu, button, link }
    public enum MenuStatus { active, inactive }
}
