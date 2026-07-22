package com.springboot.library.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;


@RestControllerAdvice
public class GlobalExceptionHandler {
	
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	// Book Not Found
	@ExceptionHandler(BookNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleBookNotFound(BookNotFoundException ex, WebRequest request){
		return buildResponse(HttpStatus.NOT_FOUND,
	            ex.getMessage(),
	            null,
	            request);
	}
	
	// Member Not Found
	@ExceptionHandler(MemberNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleMemberNotFound(MemberNotFoundException ex, WebRequest request){
		return buildResponse(HttpStatus.NOT_FOUND,
	            ex.getMessage(),
	            null,
	            request);
		
	}
	
	// Borrow Record Not Found
	@ExceptionHandler(BorrowRecordNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleBorrowRecordNotFound(BorrowRecordNotFoundException ex, WebRequest request){
		return buildResponse(HttpStatus.NOT_FOUND,
	            ex.getMessage(),
	            null,
	            request);
			
	}
	
	// Book Not Available
	@ExceptionHandler(BookNotAvailableException.class)
	public ResponseEntity<ErrorResponse> handleBookNotAvailable(BookNotAvailableException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
	            ex.getMessage(),
	            null,
	            request);
				
	}
	
	// Duplicate ISBN
	@ExceptionHandler(DuplicateIsbnException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateIsbn(DuplicateIsbnException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
	            ex.getMessage(),
	            null,
	            request);
					
	}
	
	// Duplicate Email
	@ExceptionHandler(DuplicateEmailException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateEmail(DuplicateEmailException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
	            ex.getMessage(),
	            null,
	            request);
					
	}
	
	// Already Borrowed
	@ExceptionHandler(AlreadyBorrowedException.class)
	public ResponseEntity<ErrorResponse> handleAlreadyBorrowed(AlreadyBorrowedException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
	            ex.getMessage(),
	            null,
	            request);
	}
	
	// Already Returned
	@ExceptionHandler(BookAlreadyReturnedException.class)
	public ResponseEntity<ErrorResponse> handleAlreadyReturned(BookAlreadyReturnedException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
	            ex.getMessage(),
	            null,
	            request);
	}
	
	// Borrow Limit Exceeded 
	@ExceptionHandler(BorrowLimitExceededException.class)
	public ResponseEntity<ErrorResponse> handleAlreadyReturned(BorrowLimitExceededException ex, WebRequest request){
		return buildResponse(HttpStatus.CONFLICT,
		         ex.getMessage(),
		         null,
		         request);
	}
	
	// Validation Errors
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationErrors(
	        MethodArgumentNotValidException ex,
	        WebRequest request) {

	    Map<String, String> errors = new HashMap<>();

	    ex.getBindingResult()
	            .getFieldErrors()
	            .forEach(error -> {

	            	String field = error.getField();
	                String message = error.getDefaultMessage();

	                // Priority:
	                // "cannot be blank" should override size errors

	                if (!errors.containsKey(field)
	                        || message.toLowerCase().contains("cannot be blank")) {

	                    errors.put(field, message);
	                }
	            });

	    return buildResponse(HttpStatus.BAD_REQUEST,
	    		"Validation failed",
	            errors,
	            request);
					
	}
	
	// Illegal Argument Exception
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request){
		return buildResponse(HttpStatus.BAD_REQUEST,
	            ex.getMessage(),
	            null,
	            request);
					
	}
	
	// Generic Exception
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, WebRequest request){
		log.error("Unexpected error occurred", ex);
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
				"An unexpected error occurred. " +
			            "Please try again later.",
	            null,
	            request);
					
	}
	
	// ── Helper Method ──
    private ResponseEntity<ErrorResponse>
            buildResponse(
            HttpStatus status,
            String message,
            Map<String, String> errors,
            WebRequest request) {

        ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            status.value(),
            message,
            errors,
            request.getDescription(false)
        );
        return new ResponseEntity<>(
            error, status);
    }
}
