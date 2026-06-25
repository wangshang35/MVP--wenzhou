package com.wzhoubank.repository;

import com.wzhoubank.entity.FilingRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FilingRecordRepository extends JpaRepository<FilingRecord, Long> {

    Page<FilingRecord> findByCreatedBy(String createdBy, Pageable pageable);

    Page<FilingRecord> findByStatus(FilingRecord.FilingStatus status, Pageable pageable);

    Page<FilingRecord> findByCustomerId(Long customerId, Pageable pageable);
}
