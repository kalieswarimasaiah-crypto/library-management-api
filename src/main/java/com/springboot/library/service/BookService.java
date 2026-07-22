package com.springboot.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;

public interface BookService {
	
	BookResponseDTO addBook(BookRequestDTO request);
	
	Page<BookResponseDTO> getAllBooks(Pageable pageable);
	
	BookResponseDTO getBookById(Long id);
	
	BookResponseDTO updateBook(Long id, BookRequestDTO request);
	
	void deleteById(Long id);
	
	Page<BookResponseDTO> searchBooks(String keyword, BookCategory category, 
			BookType type, Boolean availableOnly, Pageable pageable);
	

}
