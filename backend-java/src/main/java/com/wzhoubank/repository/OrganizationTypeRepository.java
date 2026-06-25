package com.wzhoubank.repository;

import com.wzhoubank.entity.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, Long> {

    Optional<OrganizationType> findByTypeCode(String typeCode);

    List<OrganizationType> findByStatus(OrganizationType.OrgTypeStatus status);
}
