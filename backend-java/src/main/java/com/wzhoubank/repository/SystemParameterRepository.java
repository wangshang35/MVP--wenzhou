package com.wzhoubank.repository;

import com.wzhoubank.entity.SystemParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SystemParameterRepository extends JpaRepository<SystemParameter, Long> {

    Optional<SystemParameter> findByParamCode(String paramCode);

    Page<SystemParameter> findByParamCategory(String paramCategory, Pageable pageable);

    Page<SystemParameter> findByStatus(SystemParameter.ParamStatus status, Pageable pageable);

    boolean existsByParamCode(String paramCode);
}
