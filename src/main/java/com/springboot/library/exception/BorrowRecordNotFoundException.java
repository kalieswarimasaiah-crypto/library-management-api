package com.springboot.library.exception;

public class BorrowRecordNotFoundException extends RuntimeException{
	
	private static final long serialVersionUID = 1L;

	public BorrowRecordNotFoundException(String message) {
		super(message);
	}

}
