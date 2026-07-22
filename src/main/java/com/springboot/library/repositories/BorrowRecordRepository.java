package com.springboot.library.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.springboot.library.entity.BorrowRecord;
import com.springboot.library.entity.BorrowStatus;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long>{
	
	// All records by members
	Page<BorrowRecord> findByMemberId(Long memberId, Pageable pageable);
	
	// Records by book Id and status
	Page<BorrowRecord> findByBookIdAndStatus(Long bookId, BorrowStatus status, Pageable pageable);
	
	// Records by member Id and status
	Page<BorrowRecord> findByMemberIdAndStatus(Long memberId, BorrowStatus status, Pageable pageable);
	
	// Records by books
	Page<BorrowRecord> findByBookId(Long BookId, Pageable pageable);
	
	// Records by status
	Page<BorrowRecord> findByStatus(BorrowStatus status, Pageable pageable);
	
	// Check if member already has this book borrowed
	Optional<BorrowRecord> findByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, BorrowStatus status);

	// Find overdue records
    @Query("SELECT b FROM BorrowRecord b " +
           "WHERE b.status = 'BORROWED' " +
           "AND b.dueDate < :today")
    List<BorrowRecord> findOverdueRecords(
            @Param("today") LocalDate today);

    // Count active borrows by member
    @Query("SELECT COUNT(b) FROM BorrowRecord b " +
           "WHERE b.member.id = :memberId " +
           "AND b.status = 'BORROWED'")
    Long countActiveBorrowsByMember(
            @Param("memberId") Long memberId);

    // Member's active borrows
    @Query("SELECT b FROM BorrowRecord b " +
           "WHERE b.member.id = :memberId " +
           "AND b.status = 'BORROWED'")
    List<BorrowRecord> findActiveBorrowsByMember(
            @Param("memberId") Long memberId);
}
