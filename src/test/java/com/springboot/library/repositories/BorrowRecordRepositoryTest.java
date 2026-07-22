package com.springboot.library.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;
import com.springboot.library.entity.BorrowRecord;
import com.springboot.library.entity.BorrowStatus;
import com.springboot.library.entity.Member;
import com.springboot.library.entity.MemberStatus;

@DataJpaTest
class BorrowRecordRepositoryTest {
	
	@Autowired
	private BorrowRecordRepository borrowRecordRepository;
	
	@Autowired
	private TestEntityManager entityManager;
	
	//Helper methods
	private Book createBook(String isbn) {
	    Book book = new Book();
	    book.setTitle("Ponniyin Selvan");
	    book.setAuthor("Kalki");
	    book.setIsbn(isbn);
	    book.setCategory(BookCategory.TAMIL_LITERATURE);
	    book.setType(BookType.PHYSICAL);
	    book.setTotalCopies(5);
	    book.setAvailableCopies(5);
	    book.setPublisher("Vikatan");
	    book.setPublishedYear(1955);
	    book.setDescription("Historical Novel");

	    return entityManager.persistAndFlush(book);
	}
	
	private Member createMember(String email) {
	    Member member = new Member();
	    member.setFirstName("Kalieswari");
	    member.setLastName("M");
	    member.setEmail(email);
	    member.setPhoneNumber("9876543210");
	    member.setStatus(MemberStatus.ACTIVE);
	    member.setMembershipDate(LocalDate.now());

	    return entityManager.persistAndFlush(member);
	}

	private BorrowRecord createBorrow(Member member,Book book,BorrowStatus status,LocalDate dueDate) {

		BorrowRecord borrow = new BorrowRecord();
		borrow.setMember(member);
		borrow.setBook(book);
		borrow.setBorrowDate(LocalDate.now().minusDays(2));
		borrow.setDueDate(dueDate);
		borrow.setStatus(status);

		return entityManager.persistAndFlush(borrow);
	}
	
	@Test
	void shouldFindBorrowRecordByMemberId() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Page<BorrowRecord> result = borrowRecordRepository.findByMemberId(member.getId(),PageRequest.of(0, 10));
	
	    assertEquals(1, result.getTotalElements());
	    assertEquals(member.getId(), result.getContent().get(0).getMember().getId());
	}
	
	@Test
	void shouldFindBorrowRecordByBookIdAndStatus() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Page<BorrowRecord> result = borrowRecordRepository.findByBookIdAndStatus(book.getId(), BorrowStatus.BORROWED, PageRequest.of(0, 10));
	    
	    assertEquals(1, result.getTotalElements());
	    assertEquals(book.getId(), result.getContent().get(0).getBook().getId());
	    assertEquals(BorrowStatus.BORROWED, result.getContent().get(0).getStatus());
	}
	
	@Test
	void shouldFindBorrowRecordByMemberIdAndStatus() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Page<BorrowRecord> result = borrowRecordRepository.findByMemberIdAndStatus(member.getId(), BorrowStatus.BORROWED, PageRequest.of(0, 10));
	    
	    assertEquals(1, result.getTotalElements());
	    assertEquals(member.getId(), result.getContent().get(0).getMember().getId());
	    assertEquals(BorrowStatus.BORROWED, result.getContent().get(0).getStatus());
	}
	
	@Test
	void shouldFindBorrowRecordByBookId() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Page<BorrowRecord> result = borrowRecordRepository.findByBookId(book.getId(),PageRequest.of(0, 10));
	
	    assertEquals(1, result.getTotalElements());
	    assertEquals(book.getId(), result.getContent().get(0).getBook().getId());
	}
	
	@Test
	void shouldFindBorrowRecordByStatus() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Page<BorrowRecord> result = borrowRecordRepository.findByStatus(BorrowStatus.BORROWED,PageRequest.of(0, 10));
	
	    assertEquals(1, result.getTotalElements());
	    assertEquals(BorrowStatus.BORROWED, result.getContent().get(0).getStatus());
	}
	
	@Test
	void shouldFindBorrowRecordByBookIdMemberIdAndStatus() {
		
		Member member = createMember("kali@gmail.com");
	    Book book = createBook("9781234567890");

	    createBorrow(member,book,BorrowStatus.BORROWED,LocalDate.now().plusDays(10));
	    
	    Optional<BorrowRecord> result = borrowRecordRepository.findByBookIdAndMemberIdAndStatus(book.getId(), member.getId(), BorrowStatus.BORROWED);
	    
	    assertTrue(result.isPresent());

	    BorrowRecord record = result.orElseThrow();

	    assertEquals(book.getId(), record.getBook().getId());
	    assertEquals(member.getId(), record.getMember().getId());
	    assertEquals(BorrowStatus.BORROWED, record.getStatus());
	}
	
	@Test
	void shouldFindOverdueRecordsSuccessfully() {
		
		Member member1 = createMember("kali@gmail.com");
		Member member2 = createMember("lalith@gmail.com");
		
		Book book1 = createBook("9781234567890");
		Book book2 = createBook("9781234567891");
		
		createBorrow(member1, book1, BorrowStatus.BORROWED,
	             LocalDate.now().minusDays(2));

		createBorrow(member2, book2, BorrowStatus.BORROWED,
	             LocalDate.now().plusDays(5));
		
		List<BorrowRecord> result = borrowRecordRepository.findOverdueRecords(LocalDate.now());
		
		assertEquals(1, result.size());
		assertEquals(book1.getId(), result.get(0).getBook().getId());
		assertEquals(BorrowStatus.BORROWED,result.get(0).getStatus());
		assertTrue(result.get(0).getDueDate().isBefore(LocalDate.now()));
	}
	
	@Test
	void shouldcountActiveBorrowsByMemberSuccessfully() {
		Member member = createMember("kali@gmail.com");
		
		Book book1 = createBook("9781234567890");
		Book book2 = createBook("9781234567891");
		
		createBorrow(member, book1, BorrowStatus.BORROWED,
	             LocalDate.now().plusDays(3));

		createBorrow(member, book2, BorrowStatus.RETURNED,
	             LocalDate.now().plusDays(5));
		
		Long count = borrowRecordRepository.countActiveBorrowsByMember(member.getId());
		
		assertEquals(1L, count);
	}
	
	@Test
	void shouldFindActiveBorrowsByMemberSuccessfully() {
		Member member = createMember("kali@gmail.com");
		
		Book book1 = createBook("9781234567890");
		Book book2 = createBook("9781234567891");
		
		createBorrow(member, book1, BorrowStatus.BORROWED,
	             LocalDate.now().plusDays(3));

		createBorrow(member, book2, BorrowStatus.RETURNED,
	             LocalDate.now().plusDays(5));
		
		List<BorrowRecord> result = borrowRecordRepository.findActiveBorrowsByMember(member.getId());
		
		assertEquals(1, result.size());
	    assertEquals(BorrowStatus.BORROWED, result.get(0).getStatus());
	    assertEquals(book1.getId(), result.get(0).getBook().getId());
	    assertEquals(member.getId(),result.get(0).getMember().getId());
	}
	
	
}
