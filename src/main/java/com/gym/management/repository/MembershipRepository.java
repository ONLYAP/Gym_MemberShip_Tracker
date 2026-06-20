package com.gym.management.repository;

import com.gym.management.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByMemberMemberIdOrderByCreatedAtDesc(Long memberId);

    Optional<Membership> findFirstByMemberMemberIdAndStatusOrderByEndDateDesc(Long memberId, Membership.MembershipStatus status);

    @Query("SELECT m FROM Membership m WHERE m.status = 'ACTIVE' AND m.endDate BETWEEN :startDate AND :endDate")
    List<Membership> findExpiringBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT m FROM Membership m WHERE m.endDate = :date AND m.status = 'ACTIVE'")
    List<Membership> findExpiringOn(@Param("date") LocalDate date);

    @Query("SELECT m FROM Membership m WHERE m.status = 'ACTIVE' AND m.endDate < CURRENT_DATE")
    List<Membership> findExpiredButActive();

    @Query("SELECT COALESCE(SUM(m.amountPaid), 0) FROM Membership m WHERE m.createdAt BETWEEN :startDateTime AND :endDateTime")
    BigDecimal getRevenueForPeriod(@Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    long countByStatus(Membership.MembershipStatus status);

    @Query("SELECT MONTH(m.createdAt) as month, COALESCE(SUM(m.amountPaid), 0) as revenue FROM Membership m WHERE YEAR(m.createdAt) = :year GROUP BY MONTH(m.createdAt) ORDER BY MONTH(m.createdAt)")
    List<Object[]> getMonthlyRevenue(@Param("year") int year);

}
