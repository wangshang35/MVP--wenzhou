package com.wzhoubank.repository;

import com.wzhoubank.entity.CustomerRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRelationRepository extends JpaRepository<CustomerRelation, Long> {

    List<CustomerRelation> findByCustomerId(Long customerId);
}
