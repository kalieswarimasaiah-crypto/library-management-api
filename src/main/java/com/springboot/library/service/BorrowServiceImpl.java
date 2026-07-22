package com.springboot.library.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.library.dto.borrow.BorrowRequestDTO;
import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookType;
import com.springboot.library.entity.BorrowRecord;
import com.springboot.library.entity.BorrowStatus;
import com.springboot.library.entity.Member;
import com.springboot.library.entity.MemberStatus;
import com.springboot.library.exception.AlreadyBorrowedException;
import com.springboot.library.exception.BookAlreadyReturnedException;
import com.springboot.library.exception.BookNotAvailableException;
import com.springboot.library.exception.BookNotFoundException;
import com.springboot.library.exception.BorrowLimitExceededException;
import com.springboot.library.exception.BorrowRecordNotFoundException;
import com.springboot.library.exception.MemberNotFoundException;
import com.springboot.library.mapper.BorrowMapper;
import com.springboot.library.repositories.BookRepository;
import com.springboot.library.repositories.BorrowRecordRepository;
import com.springboot.library.repositories.MemberRepository;

@Service
public class BorrowServiceImpl implements BorrowService {
	
	private final BorrowRecordRepository borrowRecordRepository;
	private final BookRepository bookRepository;
	private final MemberRepository memberRepository;
	
	// Maximum books a member can borrow
	private static final int MAX_BORROW_LIMIT= 5;
	
	// Due days by book type
	private static final int PHYSICAL_DUE_DAYS = 14;
	private static final int DIGITAL_DUE_DAYS = 7;
	
	public BorrowServiceImpl(BorrowRecordRepository borrowRecordRepository, 
			BookRepository bookRepository, MemberRepository memberRepository) {
		this.borrowRecordRepository = borrowRecordRepository;
		this.bookRepository = bookRepository;
		this.memberRepository = memberRepository;
	}

	@Override
	@Transactional
	public BorrowResponseDTO borrowBook(BorrowRequestDTO request) {
		
		// Step 1 - Find book
		Book book = bookRepository.findById(request.getBookId())
				.orElseThrow(() -> new BookNotFoundException(
						"Book is not found with ID: " + request.getBookId()));
		
		// Step 2 - Find member
		Member member = memberRepository.findById(request.getMemberId()).orElseThrow(() -> new MemberNotFoundException(
				"Member is not found with ID: " +request.getMemberId()));
				
		// Step 3 - Check member is active
		if(member.getStatus() != MemberStatus.ACTIVE) {
			throw new IllegalArgumentException(
					"Member account is not active. " + "Current status is " + member.getStatus());
		}
		
		// Step 4 - Check borrow limit
		Long activeBorrows = borrowRecordRepository.countActiveBorrowsByMember(member.getId());
		if(activeBorrows >= MAX_BORROW_LIMIT) {
			throw new BorrowLimitExceededException("Member has reached maximum " + "borrow limit of " + MAX_BORROW_LIMIT + " books");
		}
		
		// Step 5 - Check if already borrowed
		borrowRecordRepository.findByBookIdAndMemberIdAndStatus(book.getId(), member.getId(), BorrowStatus.BORROWED)
						.ifPresent(b -> { throw new AlreadyBorrowedException("Member has already borrowed " +book.getTitle());
			});
		
		// Step 6 - Check availability(only for physical books)
		if(book.getType() == BookType.PHYSICAL || book.getType() == BookType.BOTH) {
			if(book.getAvailableCopies() <= 0) {
				throw new BookNotAvailableException("No copies available for: " + book.getTitle());
			}
			// Decrease available copies
			book.setAvailableCopies(book.getAvailableCopies() - 1);
			bookRepository.save(book);
		}
		
		// Step 7 - Calculate due days(based on book type)
		int dueDays = book.getType() == BookType.DIGITAL ? DIGITAL_DUE_DAYS : PHYSICAL_DUE_DAYS;
		
		// Step 8 - Create borrow record
		BorrowRecord record = new BorrowRecord();
		record.setBook(book);
		record.setMember(member);
		record.setBorrowDate(LocalDate.now());
		record.setDueDate(LocalDate.now().plusDays(dueDays));
		record.setStatus(BorrowStatus.BORROWED);
		
		BorrowRecord saved = borrowRecordRepository.save(record);
		
		return BorrowMapper.toResponseDTO(saved);
	}

	@Override
	@Transactional
	public BorrowResponseDTO returnBook(Long borrowId) {
		// Step 1 - Find borrow record
		BorrowRecord record = borrowRecordRepository.findById(borrowId)
				.orElseThrow(() ->  new BorrowRecordNotFoundException(
						"Borrow record is not found with ID: "  + borrowId));
		
		// Step 2 - Not already returned
		if(record.getStatus() == BorrowStatus.RETURNED) {
			throw new BookAlreadyReturnedException("This book has already " + " been returned");
		}
		
		// Step 3 - Update return details
		record.setReturnDate(LocalDate.now());
		record.setStatus(BorrowStatus.RETURNED);
		
		// Step 4 - Increase available copies
		Book book = record.getBook();
		if(book.getType() == BookType.PHYSICAL || book.getType() == BookType.BOTH) {
			book.setAvailableCopies(book.getAvailableCopies() + 1);
			bookRepository.save(book);
		}
		
		BorrowRecord updated = borrowRecordRepository.save(record);
		return BorrowMapper.toResponseDTO(updated);
	}

	@Override
	public Page<BorrowResponseDTO> getAllBorrowRecords(Pageable pageable) {
		return borrowRecordRepository.findAll(pageable).map(BorrowMapper::toResponseDTO );
	}

	@Override
	public Page<BorrowResponseDTO> getBorrowsByMember(Long memberId, BorrowStatus status, Pageable pageable) {
		// Verify member exists
		if(!memberRepository.existsById(memberId)) {
			throw new MemberNotFoundException("Member is not found with ID: " + memberId);
		}
		
		if(status != null) {
			return borrowRecordRepository.findByMemberIdAndStatus(memberId, status, pageable).map(BorrowMapper::toResponseDTO);
		}
		return borrowRecordRepository.findByMemberId(memberId, pageable).map(BorrowMapper::toResponseDTO);
	}

	@Override
	public Page<BorrowResponseDTO> getBorrowsByBook(Long bookId, BorrowStatus status, Pageable pageable) {
		// Verify book exists
		if(!bookRepository.existsById(bookId)) {
			throw new BookNotFoundException("Book is not found with ID: " + bookId);
		}
		 
		if(status != null) {
			return borrowRecordRepository.findByBookIdAndStatus(bookId, status, pageable).map(BorrowMapper::toResponseDTO);
		}
		return borrowRecordRepository.findByBookId(bookId, pageable).map(BorrowMapper::toResponseDTO);
	}

	@Override
	public List<BorrowResponseDTO> getOverdueRecords() {
		return borrowRecordRepository.findOverdueRecords(LocalDate.now()).stream().map(BorrowMapper::toResponseDTO).collect(Collectors.toList());
	}

	@Override
	@Transactional
	public void updateOverdueStatus() {

	    List<BorrowRecord> overdueRecords = borrowRecordRepository.findOverdueRecords(LocalDate.now());

	    overdueRecords.forEach(record -> record.setStatus(BorrowStatus.OVERDUE));

	    borrowRecordRepository.saveAll(overdueRecords);
	}

}
