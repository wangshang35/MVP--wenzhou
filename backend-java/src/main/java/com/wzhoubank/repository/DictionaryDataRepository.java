package com.wzhoubank.repository;

import com.wzhoubank.entity.DictionaryData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictionaryDataRepository extends JpaRepository<DictionaryData, Long> {

    List<DictionaryData> findByDictTypeCode(String dictTypeCode);

    Optional<DictionaryData> findByDictTypeCodeAndDictCode(String dictTypeCode, String dictCode);

    List<DictionaryData> findByDictTypeCodeAndParentDictCode(String dictTypeCode, String parentDictCode);

    boolean existsByDictTypeCodeAndDictCode(String dictTypeCode, String dictCode);
}
