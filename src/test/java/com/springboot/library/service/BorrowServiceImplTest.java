package com.springboot.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.springboot.library.dto.borrow.BorrowRequestDTO;
import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookCategory;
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
import com.springboot.library.repositories.BookRepository;
import com.springboot.library.repositories.BorrowRecordRepository;
import com.springboot.library.repositories.MemberRepository;

@ExtendWith(MockitoExtension.class)
class BorrowServiceImplTest {
	
	@Mock
	private BorrowRecordRepository borrowRepository;
	
	@Mock
	private BookRepository bookRepository;
	
	@Mock
	private MemberRepository memberRepository;
	
	@InjectMocks
	private BorrowServiceImpl borrowService;
	
	//Helper methods
	
	private BorrowRequestDTO createBorrowRequest() {
	    BorrowRequestDTO request = new BorrowRequestDTO();
	    request.setBookId(1L);
	    request.setMemberId(1L);
	    return request;
	}
	
	private Book createBook(BookType type, int totalCopies, int availableCopies) {

		Book book = new Book();
		book.setId(1L);
		book.setTitle("Small Things Like These");
		book.setAuthor("Claire Keegan");
		book.setIsbn("978-0802158741");
		book.setCategory(BookCategory.LITERARY_FICTION);
		book.setType(type);
		book.setTotalCopies(totalCopies);
		book.setAvailableCopies(availableCopies);
		book.setPublisher("Grove Press");
		book.setPublishedYear(2021);
		book.setDescription("A moving novella about compassion, courage, and moral choices in a small Irish town.");

		return book;
	}
	
	private Member createMember() {
	    Member member = new Member();
	    member.setId(1L);
	    member.setFirstName("Lalith");
	    member.setLastName("C");
	    member.setEmail("lalith02@gmail.com");
	    member.setPhoneNumber("90009877787");
	    member.setStatus(MemberStatus.ACTIVE);
	    return member;
	}
	
	private BorrowRecord createBorrowRecord(Book book, Member member, LocalDate dueDate) {

		BorrowRecord record = new BorrowRecord();
		record.setId(1L);
		record.setBook(book);
		record.setMember(member);
		record.setStatus(BorrowStatus.BORROWED);
		record.setBorrowDate(LocalDate.now());
		record.setDueDate(dueDate);

		return record;
	}
	
	@Test
	void shouldBorrowBookSuccessfully() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(request.getMemberId())).thenReturn(0L);
		
		when(borrowRepository.findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED)).thenReturn(Optional.empty());
	
		when(bookRepository.save(any(Book.class))).thenReturn(book);
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.borrowBook(request);
		
		assertNotNull(response);
		
		assertEquals(book.getTitle(), response.getBookTitle());

		assertEquals(member.getFirstName() + " " + member.getLastName(), response.getMemberName());

		assertEquals(BorrowStatus.BORROWED, response.getStatus());
		
		assertEquals(4, book.getAvailableCopies());
		
		assertEquals(savedRecord.getDueDate(), response.getDueDate());
		
		verify(bookRepository).findById(request.getBookId());

		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());

		verify(borrowRepository).findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(),BorrowStatus.BORROWED);
		
		verify(bookRepository).save(any(Book.class));

		verify(borrowRepository).save(any(BorrowRecord.class));
	}
	
	@Test
	void shouldBorrowDigitalBookSuccessfully() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.DIGITAL, 999, 999);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(7));
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(request.getMemberId())).thenReturn(0L);
		
		when(borrowRepository.findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED)).thenReturn(Optional.empty());
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.borrowBook(request);
		
		assertNotNull(response);
		
		assertEquals(book.getTitle(), response.getBookTitle());

		assertEquals(member.getFirstName() + " " + member.getLastName(), response.getMemberName());

		assertEquals(BorrowStatus.BORROWED, response.getStatus());
		
		assertEquals(999, book.getAvailableCopies());
		
		assertEquals(savedRecord.getDueDate(), response.getDueDate());
		
		verify(bookRepository).findById(request.getBookId());

		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());

		verify(borrowRepository).findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(),BorrowStatus.BORROWED);
		
		verify(bookRepository, never()).save(any(Book.class));

		verify(borrowRepository).save(any(BorrowRecord.class));
	}
	
	@Test
	void shouldBorrowBookOfTypeBothSuccessfully() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.BOTH, 9, 8);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(request.getMemberId())).thenReturn(0L);
		
		when(borrowRepository.findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED)).thenReturn(Optional.empty());
		
		when(bookRepository.save(any(Book.class))).thenReturn(book);
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.borrowBook(request);
		
		assertNotNull(response);
		
		assertEquals(book.getTitle(), response.getBookTitle());

		assertEquals(member.getFirstName() + " " + member.getLastName(), response.getMemberName());

		assertEquals(BorrowStatus.BORROWED, response.getStatus());
		
		assertEquals(7, book.getAvailableCopies());
		
		assertEquals(savedRecord.getDueDate(), response.getDueDate());
		
		verify(bookRepository).findById(request.getBookId());

		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());

		verify(borrowRepository).findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(),BorrowStatus.BORROWED);
		
		verify(bookRepository).save(any(Book.class));

		verify(borrowRepository).save(any(BorrowRecord.class));
	}
	
	
	@Test
	void shouldThrowBookNotFoundExceptionWhenBorrowing() {
		BorrowRequestDTO request = createBorrowRequest();
	
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.empty());
		
		BookNotFoundException exception = assertThrows(BookNotFoundException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("Book is not found with ID: "  + request.getBookId() ,  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository, never()).findById(anyLong());

		verifyNoInteractions(borrowRepository);
		
		verify(bookRepository, never()).save(any(Book.class));
	}
	 
	@Test
	void shouldThrowMemberNotFoundExceptionWhenBorrowing() {
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.empty());
		
		MemberNotFoundException exception = assertThrows(MemberNotFoundException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("Member is not found with ID: " + request.getMemberId() ,  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository).findById(request.getMemberId());
		
		verifyNoInteractions(borrowRepository);
		
		verify(bookRepository, never()).save(any(Book.class));
		
	}
	
	@Test
	void shouldThrowIllegalArgumentExceptionWhenMemberIsInactive() {
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		Member member = createMember();
		member.setStatus(MemberStatus.INACTIVE);
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("Member account is not active. " + "Current status is " + member.getStatus() ,  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository).findById(request.getMemberId());
		
		verifyNoInteractions(borrowRepository);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verifyNoMoreInteractions(bookRepository, memberRepository);
	}
	
	@Test
	void shouldThrowBorrowLimitExceededExceptionWhenMemberReachedMaximumBorrowLimit() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		Member member = createMember();
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(member.getId())).thenReturn(5L);
		
		BorrowLimitExceededException exception = assertThrows(BorrowLimitExceededException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("Member has reached maximum borrow limit of 5 books",  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());
		
		verify(borrowRepository, never()).findByBookIdAndMemberIdAndStatus(anyLong(), anyLong(), any(BorrowStatus.class));
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verifyNoMoreInteractions(bookRepository, memberRepository, borrowRepository);
	}
	
	@Test
	void shouldThrowAlreadyBorrowedExceptionWhenMemberBorrowingAlreadyBorrowedBook() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(request.getMemberId())).thenReturn(2L);
		
		when(borrowRepository.findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED)).thenReturn(Optional.of(savedRecord));
		
		AlreadyBorrowedException exception = assertThrows(AlreadyBorrowedException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("Member has already borrowed " + book.getTitle() ,  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());
		
		verify(borrowRepository).findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verify(borrowRepository, never()).save(any(BorrowRecord.class));
		
		verifyNoMoreInteractions(bookRepository, memberRepository, borrowRepository);
	}
	
	@Test
	void shouldThrowBookNotAvailableExceptionWhenBorrowingNoCopiesAvailable() {
		
		BorrowRequestDTO request = createBorrowRequest();
		
		Book book = createBook(BookType.PHYSICAL, 5, 0);
		
		Member member = createMember();
		
		when(bookRepository.findById(request.getBookId())).thenReturn(Optional.of(book));
		
		when(memberRepository.findById(request.getMemberId())).thenReturn(Optional.of(member));
		
		when(borrowRepository.countActiveBorrowsByMember(request.getMemberId())).thenReturn(2L);
		
		when(borrowRepository.findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED)).thenReturn(Optional.empty());
		
		BookNotAvailableException exception = assertThrows(BookNotAvailableException.class, () -> { borrowService.borrowBook(request);
		});
		
		assertEquals("No copies available for: " + book.getTitle(),  exception.getMessage());
		
		verify(bookRepository).findById(request.getBookId());
		
		verify(memberRepository).findById(request.getMemberId());
		
		verify(borrowRepository).countActiveBorrowsByMember(request.getMemberId());
		
		verify(borrowRepository).findByBookIdAndMemberIdAndStatus(request.getBookId(), request.getMemberId(), BorrowStatus.BORROWED);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verify(borrowRepository, never()).save(any(BorrowRecord.class));
		
		verifyNoMoreInteractions(bookRepository, memberRepository, borrowRepository);
	}
	
	@Test
	void shouldReturnPhysicalBookSuccessfully_whenBookIsBorrowed() {
		Long borrowId = 1L;
		
		Book book = createBook(BookType.PHYSICAL, 5, 4);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		savedRecord.setBorrowDate(LocalDate.now().minusDays(5));
	
		when(borrowRepository.findById(borrowId)).thenReturn(Optional.of(savedRecord));
		
		when(bookRepository.save(any(Book.class))).thenReturn(book);
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.returnBook(borrowId);
		
		assertNotNull(response);
		
		assertEquals(BorrowStatus.RETURNED, response.getStatus());
		
		assertEquals(5, book.getAvailableCopies());
		
		assertEquals(LocalDate.now(), savedRecord.getReturnDate());
		
		verify(borrowRepository).findById(borrowId);
		
		verify(bookRepository).save(any(Book.class));
		
		verify(borrowRepository).save(any(BorrowRecord.class));
		
	}
	
	@Test
	void shouldReturnDigitalBookSuccessfully_whenBookIsBorrowed() {
		Long borrowId = 1L;
		
		Book book = createBook(BookType.DIGITAL, 999, 999);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(7));
		savedRecord.setBorrowDate(LocalDate.now().minusDays(5));
		
		when(borrowRepository.findById(borrowId)).thenReturn(Optional.of(savedRecord));
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.returnBook(borrowId);
		
		assertNotNull(response);
		
		assertEquals(BorrowStatus.RETURNED, response.getStatus());
		
		assertEquals(999, book.getAvailableCopies());
		
		assertEquals(LocalDate.now(), savedRecord.getReturnDate());
		
		verify(borrowRepository).findById(borrowId);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verify(borrowRepository).save(any(BorrowRecord.class));
		
	}
	
	@Test
	void shouldReturnBothTypeBookSuccessfully_whenBookIsBorrowed() {
		Long borrowId = 1L;
		
		Book book = createBook(BookType.BOTH, 9, 7);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		savedRecord.setBorrowDate(LocalDate.now().minusDays(5));
		
		when(borrowRepository.findById(borrowId)).thenReturn(Optional.of(savedRecord));
		
		when(bookRepository.save(any(Book.class))).thenReturn(book);
		
		when(borrowRepository.save(any(BorrowRecord.class))).thenReturn(savedRecord);
		
		BorrowResponseDTO response = borrowService.returnBook(borrowId);
		
		assertNotNull(response);
		
		assertEquals(BorrowStatus.RETURNED, response.getStatus());
		
		assertEquals(8, book.getAvailableCopies());
		
		assertEquals(LocalDate.now(), savedRecord.getReturnDate());
		
		verify(borrowRepository).findById(borrowId);
		
		verify(bookRepository).save(any(Book.class));
		
		verify(borrowRepository).save(any(BorrowRecord.class));
		
	}
	
	@Test
	void shouldThrowBorrowRecordNotFoundWhenReturning() {
		Long borrowId = 1L;
		
		BorrowRecord record = new BorrowRecord();
		record.setId(borrowId);
		
		when(borrowRepository.findById(borrowId)).thenReturn(Optional.empty());
		
		BorrowRecordNotFoundException exception = assertThrows(BorrowRecordNotFoundException.class, () -> { borrowService.returnBook(borrowId);
			});
		
		assertEquals("Borrow record is not found with ID: "  + borrowId, exception.getMessage());
		
		verify(borrowRepository).findById(borrowId);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verify(borrowRepository, never()).save(any(BorrowRecord.class));
	}
	
	@Test
	void shouldThrowBookAlreadyReturnedExceptionWhenReturning() {
		Long borrowId = 1L;
		
		BorrowRecord record = new BorrowRecord();
		record.setId(borrowId);
		record.setStatus(BorrowStatus.RETURNED);
		record.setBorrowDate(LocalDate.now().minusDays(5));
		
		when(borrowRepository.findById(borrowId)).thenReturn(Optional.of(record));
		
		BookAlreadyReturnedException exception = assertThrows(BookAlreadyReturnedException.class, () -> {borrowService.returnBook(borrowId);
		});
		
		assertEquals("This book has already " + " been returned", exception.getMessage());
		
		verify(borrowRepository).findById(borrowId);
		
		verify(bookRepository, never()).save(any(Book.class));
		
		verify(borrowRepository, never()).save(any(BorrowRecord.class));
		
		verifyNoMoreInteractions(bookRepository, borrowRepository);
		
	}
	
	@Test
	void shouldGetAllBorrowRecordsSuccessfully() {
		Pageable pageable = PageRequest.of(0, 10);
		
		Book book1 = new Book();
		book1.setTitle("Little Prince");
		
		Book book2 = new Book();
		book2.setTitle("Small Things Like These");
		
		Member member1 = new Member();
		member1.setFirstName("Lalith");
		member1.setLastName("C");

		Member member2 = new Member();
		member2.setFirstName("Kalies");
		member2.setLastName("M");
		
		BorrowRecord record1 = new BorrowRecord();
		record1.setId(1L);
		record1.setBook(book1);
		record1.setMember(member1);
		record1.setStatus(BorrowStatus.BORROWED);

		BorrowRecord record2 = new BorrowRecord();
		record2.setId(2L);
		record2.setBook(book2);
		record2.setMember(member2);
		record2.setStatus(BorrowStatus.RETURNED);
		
		Page<BorrowRecord> page = new PageImpl<>(List.of(record1, record2));
		
		when(borrowRepository.findAll(pageable)).thenReturn(page);

		Page<BorrowResponseDTO> response = borrowService.getAllBorrowRecords(pageable);

		assertEquals(2, response.getTotalElements());
		
		assertEquals(2, response.getContent().size());
		
		assertEquals(BorrowStatus.BORROWED, response.getContent().get(0).getStatus());

		assertEquals(BorrowStatus.RETURNED, response.getContent().get(1).getStatus());

		verify(borrowRepository).findAll(pageable);
	}
	
	@Test
	void shouldThrowMemberNotFoundExceptionWhenGettingBorrowsByMember() {
		Pageable pageable = PageRequest.of(0,10);
		Long memberId = 1L;
		
		when(memberRepository.existsById(memberId)).thenReturn(false);
		
		MemberNotFoundException exception = assertThrows(MemberNotFoundException.class, () -> {borrowService.getBorrowsByMember(memberId, BorrowStatus.BORROWED, pageable);
		});
		
		assertEquals("Member is not found with ID: " + memberId, exception.getMessage());
		
		verify(memberRepository).existsById(memberId);
		
		verify(borrowRepository, never()).findByMemberId(anyLong(), any(Pageable.class));
		
		verify(borrowRepository, never())
	    .findByMemberIdAndStatus(anyLong(), any(BorrowStatus.class), any(Pageable.class));
	}
	
	@Test
	void shouldGetBorrowsByMemberSuccessfullyWhenStatusIsNull() {
		Pageable pageable = PageRequest.of(0,10);
		Long memberId = 1L;
		
		Member member = createMember();
		
		Book book1 = new Book();
		book1.setTitle("Little Prince");
		
		Book book2 = new Book();
		book2.setTitle("Small Things Like These");
		
		
		BorrowRecord record1 = new BorrowRecord();
		record1.setId(1L);
		record1.setBook(book1);
		record1.setMember(member);
		record1.setStatus(BorrowStatus.BORROWED);

		BorrowRecord record2 = new BorrowRecord();
		record2.setId(2L);
		record2.setBook(book2);
		record2.setMember(member);
		record2.setStatus(BorrowStatus.RETURNED);
		
		Page<BorrowRecord> page = new PageImpl<>(List.of(record1, record2));
		
		when(memberRepository.existsById(memberId)).thenReturn(true);
		
		when(borrowRepository.findByMemberId(memberId, pageable)).thenReturn(page);
		
		Page<BorrowResponseDTO> response = borrowService.getBorrowsByMember(memberId, null, pageable);
		
		assertEquals(2, response.getTotalElements());
		
		assertEquals(2, response.getContent().size());
		
		assertEquals(BorrowStatus.BORROWED, response.getContent().get(0).getStatus());

		assertEquals(BorrowStatus.RETURNED, response.getContent().get(1).getStatus());
		
		verify(memberRepository).existsById(memberId);

		verify(borrowRepository).findByMemberId(memberId, pageable);
		
		verify(borrowRepository, never())
	    .findByMemberIdAndStatus(anyLong(), any(BorrowStatus.class), any(Pageable.class));
		
	}
	
	@Test
	void shouldGetBorrowsByMemberSuccessfullyWhenStatusIsProvided() {
		
		Pageable pageable = PageRequest.of(0,10);
		Long memberId = 1L;
		
		Member member = createMember();
		
		Book book1 = new Book();
		book1.setTitle("Little Prince");
		
		Book book2 = new Book();
		book2.setTitle("Small Things Like These");
		
		
		BorrowRecord record1 = new BorrowRecord();
		record1.setId(1L);
		record1.setBook(book1);
		record1.setMember(member);
		record1.setStatus(BorrowStatus.BORROWED);

		BorrowRecord record2 = new BorrowRecord();
		record2.setId(2L);
		record2.setBook(book2);
		record2.setMember(member);
		record2.setStatus(BorrowStatus.RETURNED);
		
		Page<BorrowRecord> page = new PageImpl<>(List.of(record2));
		
		when(memberRepository.existsById(memberId)).thenReturn(true);
		
		when(borrowRepository.findByMemberIdAndStatus(memberId, BorrowStatus.RETURNED, pageable)).thenReturn(page);
		
		Page<BorrowResponseDTO> response = borrowService.getBorrowsByMember(memberId, BorrowStatus.RETURNED, pageable);
		
		assertEquals(1, response.getTotalElements());
		
		assertEquals(1, response.getContent().size());

		assertEquals(BorrowStatus.RETURNED, response.getContent().get(0).getStatus());
		
		verify(memberRepository).existsById(memberId);

		verify(borrowRepository).findByMemberIdAndStatus(memberId, BorrowStatus.RETURNED, pageable);
		
		verify(borrowRepository, never()).findByMemberId(anyLong(), any(Pageable.class));
		
	}
	
	@Test
	void shouldThrowBookNotFoundExceptionWhenGettingBorrowsByBook() {
		Pageable pageable = PageRequest.of(0,10);
		Long bookId = 1L;
		
		when(bookRepository.existsById(bookId)).thenReturn(false);
		
		BookNotFoundException exception = assertThrows(BookNotFoundException.class, () -> {borrowService.getBorrowsByBook(bookId, BorrowStatus.BORROWED, pageable);
		});
		
		assertEquals("Book is not found with ID: " + bookId, exception.getMessage());
		
		verify(bookRepository).existsById(bookId);
		
		verify(borrowRepository, never()).findByBookId(anyLong(), any(Pageable.class));
		
		verify(borrowRepository, never())
	    .findByBookIdAndStatus(anyLong(), any(BorrowStatus.class), any(Pageable.class));
	}
	
	@Test
	void shouldGetBorrowsByBookSuccessfullyWhenStatusIsNull() {
		Pageable pageable = PageRequest.of(0,10);
		Long bookId = 1L;
		
		Book book = createBook(BookType.BOTH, 9, 7);
		
		Member member1 = createMember();
		
		Member member2 = new Member();
		member2.setId(2L);
		member2.setFirstName("Kalies");
		member2.setLastName("M");
		member2.setEmail("kalies456@gmail.com");
		member2.setPhoneNumber("9809080900");
		member2.setStatus(MemberStatus.ACTIVE);
		
		BorrowRecord record1 = new BorrowRecord();
		record1.setId(1L);
		record1.setBook(book);
		record1.setMember(member1);
		record1.setStatus(BorrowStatus.BORROWED);

		BorrowRecord record2 = new BorrowRecord();
		record2.setId(2L);
		record2.setBook(book);
		record2.setMember(member2);
		record2.setStatus(BorrowStatus.RETURNED);
		
		Page<BorrowRecord> page = new PageImpl<>(List.of(record1, record2));
		
		when(bookRepository.existsById(bookId)).thenReturn(true);
		
		when(borrowRepository.findByBookId(bookId, pageable)).thenReturn(page);
		
		Page<BorrowResponseDTO> response = borrowService.getBorrowsByBook(bookId, null, pageable);
		
		assertEquals(2, response.getTotalElements());
		
		assertEquals(2, response.getContent().size());
		
		assertEquals("Small Things Like These", response.getContent().get(0).getBookTitle());
		
		assertEquals(BorrowStatus.BORROWED, response.getContent().get(0).getStatus());

		assertEquals(BorrowStatus.RETURNED, response.getContent().get(1).getStatus());
		
		verify(bookRepository).existsById(bookId);

		verify(borrowRepository).findByBookId(bookId, pageable);
		
		verify(borrowRepository, never())
	    .findByBookIdAndStatus(anyLong(), any(BorrowStatus.class), any(Pageable.class));
		
	}
	
	@Test
	void shouldGetBorrowsByBookSuccessfullyWhenStatusIsProvided() {
		
		Pageable pageable = PageRequest.of(0,10);
		Long bookId = 1L;
		
		Book book = createBook(BookType.BOTH, 7, 9);
		
		Member member1 = createMember();
		
		Member member2 = new Member();
		member2.setId(2L);
		member2.setFirstName("Kalies");
		member2.setLastName("M");
		member2.setEmail("kalies456@gmail.com");
		member2.setPhoneNumber("9809080900");
		member2.setStatus(MemberStatus.ACTIVE);
		
		BorrowRecord record1 = new BorrowRecord();
		record1.setId(1L);
		record1.setBook(book);
		record1.setMember(member1);
		record1.setStatus(BorrowStatus.BORROWED);

		BorrowRecord record2 = new BorrowRecord();
		record2.setId(2L);
		record2.setBook(book);
		record2.setMember(member2);
		record2.setStatus(BorrowStatus.RETURNED);
		
		Page<BorrowRecord> page = new PageImpl<>(List.of(record1));
		
		when(bookRepository.existsById(bookId)).thenReturn(true);
		
		when(borrowRepository.findByBookIdAndStatus(bookId, BorrowStatus.BORROWED, pageable)).thenReturn(page);
		
		Page<BorrowResponseDTO> response = borrowService.getBorrowsByBook(bookId, BorrowStatus.BORROWED, pageable);
		
		assertEquals(1, response.getTotalElements());
		
		assertEquals(1, response.getContent().size());

		assertEquals(BorrowStatus.BORROWED, response.getContent().get(0).getStatus());
		
		verify(bookRepository).existsById(bookId);

		verify(borrowRepository).findByBookIdAndStatus(bookId, BorrowStatus.BORROWED, pageable);
		
		verify(borrowRepository, never())
	    .findByBookId(anyLong(), any(Pageable.class));
		
	}
	
	@Test
	void shouldGetOverdueRecordsSuccessfully() {

		Book book = createBook(BookType.PHYSICAL, 5, 5);
		
		Member member = createMember();
		
		BorrowRecord savedRecord = createBorrowRecord(book, member, LocalDate.now().plusDays(14));
		savedRecord.setBorrowDate(LocalDate.now().minusDays(20));
		savedRecord.setDueDate(LocalDate.now().minusDays(5));

	    when(borrowRepository.findOverdueRecords(LocalDate.now())).thenReturn(List.of(savedRecord));

	    List<BorrowResponseDTO> response = borrowService.getOverdueRecords();

	    assertEquals(1, response.size());

	    assertEquals("Small Things Like These", response.get(0).getBookTitle());

	    assertEquals(BorrowStatus.BORROWED, response.get(0).getStatus());

	    verify(borrowRepository).findOverdueRecords(LocalDate.now());
	}
	
	@Test
	void shouldUpdateOverdueStatusSuccessfully() {

	    BorrowRecord record1 = new BorrowRecord();
	    record1.setStatus(BorrowStatus.BORROWED);

	    BorrowRecord record2 = new BorrowRecord();
	    record2.setStatus(BorrowStatus.BORROWED);

	    List<BorrowRecord> overdueRecords = List.of(record1, record2);

	    when(borrowRepository.findOverdueRecords(LocalDate.now())).thenReturn(overdueRecords);

	    borrowService.updateOverdueStatus();

	    assertEquals(BorrowStatus.OVERDUE, record1.getStatus());

	    assertEquals(BorrowStatus.OVERDUE,record2.getStatus());

	    verify(borrowRepository).findOverdueRecords(LocalDate.now());

	    verify(borrowRepository).saveAll(overdueRecords);
	}


}
