package com.springboot.library.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;

public interface BookRepository extends JpaRepository<Book, Long> , JpaSpecificationExecutor<Book>{
	
	// Check duplicate ISBN
	boolean existsByIsbn(String isbn);
	boolean existsByIsbnAndIdNot(String isbn, Long id);
	
	// Search by author
	Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);
	
	// Search by title
	Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
	
	// Filter by category
	Page<Book> findByCategory(BookCategory category, Pageable pageable);
	
	// Filter by type
	Page<Book> findByType(BookType type, Pageable pageable);
	
	// Find by ISBN
	Optional<Book> findByIsbn(String isbn);
	
	// Available books only
	Page<Book> findByAvailableCopiesGreaterThan(Integer copies, Pageable pageable);
	

}
