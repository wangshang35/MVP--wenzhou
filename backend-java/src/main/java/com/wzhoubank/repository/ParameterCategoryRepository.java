package com.wzhoubank.repository;

import com.wzhoubank.entity.ParameterCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParameterCategoryRepository extends JpaRepository<ParameterCategory, Long> {

    Optional<ParameterCategory> findByCategoryCode(String categoryCode);

    List<ParameterCategory> findByParentId(Long parentId);

    List<ParameterCategory> findByStatus(ParameterCategory.CategoryStatus status);
}
