package com.springboot.library.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;
import com.springboot.library.service.BookService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
@Tag(name = "Books", description = "APIs for managing books")
public class BookController {
	
	private final BookService bookService;
	
	public BookController(BookService bookService) {
		this.bookService = bookService;
	}
	
	@PostMapping
	@Operation(summary = "Add a new book")
	public ResponseEntity<BookResponseDTO> addBook(@Valid @RequestBody BookRequestDTO request){
		return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(request));
	}
	
	@GetMapping
	@Operation(summary = "Get all books with optional " + " search and filters")
	public ResponseEntity<Page<BookResponseDTO>> getAllBooks(@RequestParam(required = false) String keyword, 
			@RequestParam(required = false) BookCategory category, @RequestParam(required = false) BookType type,
			@RequestParam(required= false) Boolean availableOnly, Pageable pageable ){
		return ResponseEntity.status(HttpStatus.OK).body(bookService.searchBooks(keyword, category, type, availableOnly, pageable));
	}
	
	@GetMapping("/{id}")
	@Operation(summary = "Get book by ID")
	public ResponseEntity<BookResponseDTO> getBookByid(@PathVariable Long id){
		return ResponseEntity.ok(bookService.getBookById(id));
	}
	
	@PutMapping("/{id}")
	@Operation(summary = "Update book by ID")
	public ResponseEntity<BookResponseDTO> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequestDTO request) {
		return ResponseEntity.ok(bookService.updateBook(id, request));
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary ="Delete book by ID")
	public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
		bookService.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
