package com.springboot.library.exception;

public class BookAlreadyReturnedException extends RuntimeException{
	
	private static final long serialVersionUID = 1L;

	public BookAlreadyReturnedException(String message) {
		super(message);
	}

}
