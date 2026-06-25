package com.wzhoubank.repository;

import com.wzhoubank.entity.PoolReturnRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PoolReturnRuleRepository extends JpaRepository<PoolReturnRule, Long> {

    List<PoolReturnRule> findByEnabledTrueOrderByPriorityAsc();

    List<PoolReturnRule> findAllByOrderByPriorityAsc();

    Optional<PoolReturnRule> findByRuleCode(String ruleCode);

    boolean existsByRuleCode(String ruleCode);

    long countByEnabledTrue();
}
