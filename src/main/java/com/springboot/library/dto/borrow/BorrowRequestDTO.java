package com.springboot.library.dto.borrow;

import jakarta.validation.constraints.NotNull;

public class BorrowRequestDTO {
	
	@NotNull(message = "Book ID is required")
	private Long bookId;
	
	@NotNull(message = "Book ID is required")
	private Long memberId;
	
	public BorrowRequestDTO() { }

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public Long getMemberId() {
		return memberId;
	}

	public void setMemberId(Long memberId) {
		this.memberId = memberId;
	}
	
	

}
