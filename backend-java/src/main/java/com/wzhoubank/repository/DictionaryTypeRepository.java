package com.wzhoubank.repository;

import com.wzhoubank.entity.DictionaryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictionaryTypeRepository extends JpaRepository<DictionaryType, Long> {

    Optional<DictionaryType> findByDictTypeCode(String dictTypeCode);

    List<DictionaryType> findByStatus(DictionaryType.DictTypeStatus status);

    boolean existsByDictTypeCode(String dictTypeCode);
}
