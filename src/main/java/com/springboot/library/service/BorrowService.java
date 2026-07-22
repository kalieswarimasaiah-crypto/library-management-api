package com.springboot.library.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.springboot.library.dto.borrow.BorrowRequestDTO;
import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.BorrowStatus;

public interface BorrowService {
	
	BorrowResponseDTO borrowBook(BorrowRequestDTO request);
	
	BorrowResponseDTO returnBook(Long borrowId);
	
	Page<BorrowResponseDTO> getAllBorrowRecords(Pageable pageable);
	
	Page<BorrowResponseDTO> getBorrowsByMember(Long memberId, BorrowStatus status, Pageable pageable);
	
	Page<BorrowResponseDTO> getBorrowsByBook(Long bookId, BorrowStatus status,Pageable pageable);
	
	List<BorrowResponseDTO> getOverdueRecords();
	
	void updateOverdueStatus();

}
