package com.springboot.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;
import com.springboot.library.exception.BookNotFoundException;
import com.springboot.library.exception.DuplicateIsbnException;
import com.springboot.library.mapper.BookMapper;
import com.springboot.library.repositories.BookRepository;

@Service
public class BookServiceImpl implements BookService{
	
	private final BookRepository bookRepository;
	
	public BookServiceImpl(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	@Override
	@Transactional
	public BookResponseDTO addBook(BookRequestDTO request) {
		if(request.getIsbn()!= null && !request.getIsbn().isBlank() && bookRepository.existsByIsbn(request.getIsbn().trim())){
			throw new DuplicateIsbnException("Book already exists with ISBN: " + request.getIsbn());
		}
		Book book = BookMapper.toEntity(request);
		Book savedBook = bookRepository.save(book);
		return BookMapper.toResponseDTO(savedBook);
	}

	@Override
	public Page<BookResponseDTO> getAllBooks(Pageable pageable) {
		return bookRepository.findAll(pageable).map(BookMapper :: toResponseDTO);
	}
	

	@Override
	public BookResponseDTO getBookById(Long id) {
		Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));
		return BookMapper.toResponseDTO(book);
	}

	@Override
	@Transactional
	public BookResponseDTO updateBook(Long id, BookRequestDTO request) {
		Book existingBook = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));
		
		// Check duplicate ISBN
		if(request.getIsbn() != null && !request.getIsbn().isBlank() && bookRepository.existsByIsbnAndIdNot(request.getIsbn().trim(), id)){
			 throw new DuplicateIsbnException("Book already exists with ISBN: " + request.getIsbn());
		 }
		
		 BookMapper.updateEntityFromDTO(request, existingBook);
		 Book updatedBook = bookRepository.save(existingBook);
		return BookMapper.toResponseDTO(updatedBook);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if(!bookRepository.existsById(id)) { 
			throw new BookNotFoundException("Book not found with ID: " + id);
		}
		bookRepository.deleteById(id);
		
	}

	@Override
	public Page<BookResponseDTO> searchBooks(String keyword, BookCategory category, BookType type,
			Boolean availableOnly, Pageable pageable) {
		// JPA specification
		Specification<Book> spec = Specification.where(null);
		
		//keyword filter
		if(keyword != null && !keyword.trim().isEmpty()) {
			String trimmed = keyword.trim().toLowerCase();
			spec = spec.and((root, query, cb) ->
            cb.or(
                cb.like(
                    cb.lower(root.get("title")),
                    "%" + trimmed + "%"),
                cb.like(
                    cb.lower(root.get("author")),
                    "%" + trimmed + "%")
            ));
		}
		
		//Category Filter
		if (category != null) {
            spec = spec.and((root, query, cb) ->
                cb.equal(
                    root.get("category"),
                    category));
        }
		
		// type filter
		if (type != null) {
            spec = spec.and((root, query, cb) ->
                cb.equal(
                    root.get("type"),
                    type));
        }
		
		// available only filter
        if (Boolean.TRUE.equals(availableOnly)) {
            spec = spec.and((root, query, cb) ->
                cb.greaterThan(
                    root.get("availableCopies"),
                    0));
        }
        
	return bookRepository.findAll(spec, pageable).map(BookMapper::toResponseDTO);
}
		
		
            

}
