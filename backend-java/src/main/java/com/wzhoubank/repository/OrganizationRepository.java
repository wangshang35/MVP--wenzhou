package com.wzhoubank.repository;

import com.wzhoubank.entity.Organization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    Optional<Organization> findByOrgId(String orgId);

    Optional<Organization> findByOrgCode(String orgCode);

    List<Organization> findByParentId(Long parentId);

    List<Organization> findByStatus(Organization.OrgStatus status);

    List<Organization> findByParentIdIsNull();

    Page<Organization> findByOrgNameContaining(String name, Pageable pageable);

    boolean existsByOrgCode(String orgCode);
}
