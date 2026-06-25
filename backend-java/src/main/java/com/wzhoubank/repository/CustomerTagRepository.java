package com.wzhoubank.repository;

import com.wzhoubank.entity.CustomerTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerTagRepository extends JpaRepository<CustomerTag, Long> {

    List<CustomerTag> findByCustomerId(Long customerId);

    void deleteByIdAndCustomerId(Long id, Long customerId);
}
