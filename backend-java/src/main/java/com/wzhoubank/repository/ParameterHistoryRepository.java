package com.wzhoubank.repository;

import com.wzhoubank.entity.ParameterHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParameterHistoryRepository extends JpaRepository<ParameterHistory, Long> {

    List<ParameterHistory> findByParamIdOrderByVersionDesc(Long paramId);
}
