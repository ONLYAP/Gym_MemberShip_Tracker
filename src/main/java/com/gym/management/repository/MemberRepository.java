package com.gym.management.repository;

import com.gym.management.model.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    @Query("SELECT m FROM Member m WHERE (LOWER(m.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR m.phone LIKE CONCAT('%', :keyword, '%'))")
    Page<Member> searchMembers(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT m FROM Member m WHERE (LOWER(m.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR m.phone LIKE CONCAT('%', :keyword, '%')) " +
            "AND m.status = :status")
    Page<Member> searchMembersByStatus(@Param("keyword") String keyword, @Param("status") Member.MemberStatus status, Pageable pageable);

    Page<Member> findByStatus(Member.MemberStatus status, Pageable pageable);

    long countByStatus(Member.MemberStatus status);

    List<Member> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(m) FROM Member m WHERE m.joinDate BETWEEN :startDate AND :endDate")
    long countByJoinDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

}
