package com.springboot.library.dto.borrow;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.springboot.library.entity.BorrowStatus;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BorrowResponseDTO {
	
	private Long id;
	private Long bookId;
	private String bookTitle;
	private String bookAuthor;
	private Long memberId;
	private String memberName;
	private LocalDate borrowDate;
	private LocalDate dueDate;
	private LocalDate returnDate;
	private BorrowStatus status;
	
	public BorrowResponseDTO() { }
	
	public BorrowResponseDTO(Long id, Long bookId, String bookTitle, String bookAuthor, 
							Long memberId, String memberName, LocalDate borrowDate, LocalDate dueDate,
							LocalDate returnDate, BorrowStatus status) {
		this.id = id;
		this.bookId = bookId;
		this.bookTitle = bookTitle;
		this.bookAuthor = bookAuthor;
		this.memberId = memberId;
		this.memberName = memberName;
		this.borrowDate = borrowDate;
		this.dueDate = dueDate;
		this.returnDate = returnDate;		
		this.status = status;		
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getBookTitle() {
		return bookTitle;
	}

	public void setBookTitle(String bookTitle) {
		this.bookTitle = bookTitle;
	}

	public String getBookAuthor() {
		return bookAuthor;
	}

	public void setBookAuthor(String bookAuthor) {
		this.bookAuthor = bookAuthor;
	}

	public Long getMemberId() {
		return memberId;
	}

	public void setMemberId(Long memberId) {
		this.memberId = memberId;
	}

	public String getMemberName() {
		return memberName;
	}

	public void setMemberName(String memberName) {
		this.memberName = memberName;
	}

	public LocalDate getBorrowDate() {
		return borrowDate;
	}

	public void setBorrowDate(LocalDate borrowDate) {
		this.borrowDate = borrowDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public LocalDate getReturnDate() {
		return returnDate;
	}

	public void setReturnDate(LocalDate returnDate) {
		this.returnDate = returnDate;
	}

	public BorrowStatus getStatus() {
		return status;
	}

	public void setStatus(BorrowStatus status) {
		this.status = status;
	}
	
	

}
