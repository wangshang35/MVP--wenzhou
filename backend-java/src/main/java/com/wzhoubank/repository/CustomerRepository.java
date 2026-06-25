package com.wzhoubank.repository;

import com.wzhoubank.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerNo(String customerNo);

    Page<Customer> findByManagerId(String managerId, Pageable pageable);

    Page<Customer> findByCustomerType(Customer.CustomerType customerType, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.customerName LIKE %:keyword% OR c.customerNo LIKE %:keyword%")
    Page<Customer> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByCustomerNo(String customerNo);

    Page<Customer> findByManagerIdIsNull(Pageable pageable);

    Page<Customer> findByManagerIdIsNullAndIndustry(String industry, Pageable pageable);

    Page<Customer> findByManagerIdIsNullAndAddressContaining(String region, Pageable pageable);

    List<Customer> findByManagerIdNotNull();

    long countByManagerIdIsNull();

    @Query("SELECT c FROM Customer c WHERE c.managerId IS NULL AND (c.customerName LIKE %:keyword% OR c.customerNo LIKE %:keyword%)")
    Page<Customer> searchPublicPoolByKeyword(@Param("keyword") String keyword, Pageable pageable);

    long countByManagerId(String managerId);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.managerId IS NOT NULL AND c.updatedAt >= :since")
    long countClaimedToday(@Param("since") LocalDateTime since);

    @Query("SELECT c FROM Customer c WHERE c.managerId = :managerId AND (c.customerName LIKE %:keyword% OR c.customerNo LIKE %:keyword%)")
    Page<Customer> searchByManagerIdAndKeyword(@Param("managerId") String managerId, @Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.managerId = :managerId AND c.protectionEndDate > :now")
    long countProtectedByManagerId(@Param("managerId") String managerId, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.managerId IS NULL AND c.coolingEndDate IS NOT NULL AND c.coolingEndDate > :now")
    long countCoolingInPublicPool(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.managerId IS NULL AND c.poolEntryDate >= :since")
    long countTodayNewInPool(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.managerId IS NOT NULL AND c.protectionEndDate IS NOT NULL AND c.protectionEndDate > :now")
    long countAllInProtection(@Param("now") LocalDateTime now);

    @Query("SELECT c FROM Customer c WHERE c.managerId IS NULL AND c.coolingEndDate IS NOT NULL AND c.coolingEndDate > :now")
    Page<Customer> findCoolingCustomers(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.managerId IS NULL AND c.poolEntryDate >= :since")
    Page<Customer> findTodayNewInPool(@Param("since") LocalDateTime since, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.managerId IS NULL AND (c.coolingEndDate IS NULL OR c.coolingEndDate <= :now)")
    Page<Customer> findAvailableCustomers(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.managerId = :managerId AND c.protectionEndDate IS NOT NULL AND c.protectionEndDate > :now")
    Page<Customer> findProtectedByManager(@Param("managerId") String managerId, @Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.status = 'active' AND " +
           "(:keyword IS NULL OR c.customerName LIKE %:keyword% OR c.customerNo LIKE %:keyword%) AND " +
           "(:industry IS NULL OR c.industry = :industry) AND " +
           "(:region IS NULL OR c.address LIKE %:region%)")
    Page<Customer> findNearbyCustomers(
            @Param("keyword") String keyword,
            @Param("industry") String industry,
            @Param("region") String region,
            Pageable pageable);

    @Query("SELECT DISTINCT c.industry FROM Customer c WHERE c.industry IS NOT NULL AND c.industry != '' ORDER BY c.industry")
    List<String> findDistinctIndustries();
}
