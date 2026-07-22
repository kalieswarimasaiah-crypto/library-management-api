package com.springboot.library.mapper;

import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.BorrowRecord;

public final class BorrowMapper {
	
	private BorrowMapper() { }
	
	public static BorrowResponseDTO toResponseDTO(BorrowRecord record) {
		return new BorrowResponseDTO(
				record.getId(), 
				record.getBook().getId(), 
				record.getBook().getTitle(), 
				record.getBook().getAuthor(), 
				record.getMember().getId(), 
				record.getMember().getFirstName() + " " + record.getMember().getLastName(), 
				record.getBorrowDate(), 
				record.getDueDate(), 
				record.getReturnDate(), 
				record.getStatus());
	}

}
