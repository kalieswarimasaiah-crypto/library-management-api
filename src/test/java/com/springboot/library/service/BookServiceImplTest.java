package com.springboot.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.Book;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;
import com.springboot.library.exception.BookNotFoundException;
import com.springboot.library.exception.DuplicateIsbnException;
import com.springboot.library.repositories.BookRepository;


@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {
	
	@Mock
	private BookRepository bookRepository;
	
	@InjectMocks
	private BookServiceImpl bookService;
	
	private final Pageable pageable = PageRequest.of(0, 10);
	
	//Helper methods
	private BookRequestDTO createBookRequest() {
	    BookRequestDTO request = new BookRequestDTO();
	    request.setTitle("The Little Prince");
	    request.setAuthor("Antoine de Saint-Exupéry");
	    request.setIsbn("978-0156012195");
	    request.setCategory(BookCategory.CHILDREN);
	    request.setType(BookType.BOTH);
	    request.setTotalCopies(6);
	    request.setPublisher("Harcourt");
	    request.setPublishedYear(1943);
	    request.setDescription("Sample Description");
	    return request;
	}

	private Book createBook() {
	    Book book = new Book();
	    book.setId(1L);
	    book.setTitle("The Little Prince");
	    book.setAuthor("Antoine de Saint-Exupéry");
	    book.setIsbn("978-0156012195");
	    book.setCategory(BookCategory.CHILDREN);
	    book.setType(BookType.BOTH);
	    book.setTotalCopies(6);
	    book.setAvailableCopies(4);
	    book.setPublisher("Harcourt");
	    book.setPublishedYear(1943);
	    book.setDescription("A timeless classic exploring friendship, love, and the meaning of life through the eyes of a young prince.");
	    return book;
	}
	
	private Book createBook2() {
	    Book book = new Book();
	    book.setId(2L);
	    book.setTitle("Velpari");
	    book.setAuthor("Su. Venkatesan");
	    book.setIsbn("978-9382578888");
	    book.setCategory(BookCategory.TAMIL_LITERATURE);
	    book.setType(BookType.PHYSICAL);
	    book.setTotalCopies(6);
	    book.setAvailableCopies(2);
	    book.setPublisher("Sixth Sense Publications");
	    book.setPublishedYear(2018);
	    book.setDescription("An epic Tamil historical novel based on the legendary king Vel Pari and the Sangam era.");
	    return book;
	}
	
	@Test
	void shouldAddBookSuccessfully() {
		
		BookRequestDTO request = createBookRequest();
		Book savedBook = createBook();
		
		when(bookRepository.existsByIsbn(request.getIsbn())).thenReturn(false);
		
		when(bookRepository.save(any(Book.class))).thenReturn(savedBook);
		
		BookResponseDTO response = bookService.addBook(request);
		
		assertEquals(savedBook.getTitle(), response.getTitle());
		
		assertEquals(savedBook.getAuthor(), response.getAuthor());
		
		assertEquals(savedBook.getIsbn(), response.getIsbn());
		
		verify(bookRepository).existsByIsbn(request.getIsbn());
		
		verify(bookRepository).save(any(Book.class));
		
	}
	
	@Test
	void shouldThrowDuplicateIsbnException() {
		BookRequestDTO request = createBookRequest();
		
		when(bookRepository.existsByIsbn(request.getIsbn())).thenReturn(true);
		
		DuplicateIsbnException exception = assertThrows(DuplicateIsbnException.class, () -> {
            bookService.addBook(request);
		
	});
		assertEquals("Book already exists with ISBN: " + request.getIsbn(), exception.getMessage());
		
		verify(bookRepository).existsByIsbn(request.getIsbn());
		
		verify(bookRepository, never()).save(any(Book.class));
	}
	
	@Test
	void shouldGetBookByIdSuccessfully() {
		Book book = createBook();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		
		BookResponseDTO response = bookService.getBookById(1L);
		
		assertEquals(book.getTitle(), response.getTitle());
		
		assertEquals(book.getAuthor(), response.getAuthor());
		
		assertEquals(book.getIsbn(), response.getIsbn());
		
		verify(bookRepository).findById(1L);
	}
	
	@Test
	void shouldThrowBookNotFoundException() {
		Long bookId = 2L;
		
		when(bookRepository.findById(bookId)).thenReturn(Optional.empty());
	
		BookNotFoundException exception = assertThrows(BookNotFoundException.class, () -> { bookService.getBookById(bookId);
		});
		
		assertEquals("Book not found with ID: "  + bookId ,  exception.getMessage());
		
		verify(bookRepository).findById(bookId);
		
	}
	
	@Test
	void shouldGetAllBooksSuccessfully() {
		
		Page<Book> bookPage = new PageImpl<>(List.of(createBook(), createBook2()),pageable,2);

	    when(bookRepository.findAll(pageable)).thenReturn(bookPage);

	    Page<BookResponseDTO> result = bookService.getAllBooks(pageable);

	    assertEquals(2, result.getTotalElements());

	    assertEquals("The Little Prince",result.getContent().get(0).getTitle());

	    assertEquals("Velpari",result.getContent().get(1).getTitle());

	    verify(bookRepository).findAll(pageable);
	}
	
	@Test
	void shouldReturnEmptyPageWhenNoBooksExist() {

	    Page<Book> emptyPage = Page.empty(pageable);

	    when(bookRepository.findAll(pageable)).thenReturn(emptyPage);

	    Page<BookResponseDTO> result = bookService.getAllBooks(pageable);

	    assertTrue(result.isEmpty());

	    verify(bookRepository).findAll(pageable);
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenNoFiltersProvided() {

	    Page<Book> bookPage = new PageImpl<>(List.of(createBook(), createBook2()),pageable,2);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);

	    Page<BookResponseDTO> result = bookService.searchBooks(null, null, null, null, pageable);

	    assertEquals(2, result.getTotalElements());

	    assertEquals("The Little Prince",result.getContent().get(0).getTitle());

	    assertEquals("Velpari",result.getContent().get(1).getTitle());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenAllFiltersProvided() {
		
	    Page<Book> bookPage = new PageImpl<>(List.of(createBook2()),pageable,1);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
	    
	    Page<BookResponseDTO> result = bookService.searchBooks("Vel",BookCategory.TAMIL_LITERATURE,BookType.PHYSICAL,true,pageable);

	    assertEquals(1, result.getTotalElements());

	    BookResponseDTO book = result.getContent().get(0);

	    assertEquals("Velpari", book.getTitle());
	    assertEquals(BookCategory.TAMIL_LITERATURE, book.getCategory());
	    assertEquals(BookType.PHYSICAL, book.getType());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldReturnEmptyPageWhenNoBooksMatchSearchCriteria() {
	    Page<Book> emptyPage = new PageImpl<>(List.of(), pageable, 0);
	    
	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

	    Page<BookResponseDTO> result = bookService.searchBooks("vel",BookCategory.HISTORY,BookType.PHYSICAL,true,pageable);
	    
	    assertTrue(result.isEmpty());
	    assertEquals(0, result.getTotalElements());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenKeywordProvided() {

	    Page<Book> bookPage = new PageImpl<>(List.of(createBook()),pageable,1);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable)))
	            .thenReturn(bookPage);

	    Page<BookResponseDTO> result =
	            bookService.searchBooks("prince", null, null, null, pageable);

	    assertEquals(1, result.getTotalElements());

	    assertEquals("The Little Prince",result.getContent().get(0).getTitle());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenCategoryProvided() {

	    Page<Book> bookPage = new PageImpl<>(List.of(createBook()),pageable,1);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);

	    Page<BookResponseDTO> result = bookService.searchBooks(null, BookCategory.CHILDREN, null, null, pageable);

	    assertEquals(1, result.getTotalElements());

	    assertEquals("The Little Prince",result.getContent().get(0).getTitle());
	    
	    assertEquals(BookCategory.CHILDREN,result.getContent().get(0).getCategory());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenTypeProvided() {

	    Page<Book> bookPage = new PageImpl<>(List.of(createBook2()),pageable,1);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);

	    Page<BookResponseDTO> result = bookService.searchBooks(null, null, BookType.PHYSICAL, null, pageable);

	    assertEquals(1, result.getTotalElements());

	    assertEquals("Velpari",result.getContent().get(0).getTitle());
	    
	    assertEquals(BookType.PHYSICAL,result.getContent().get(0).getType());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	@Test
	void shouldSearchBooksSuccessfullyWhenAvailableOnlyProvided() {

	    Page<Book> bookPage = new PageImpl<>(List.of(createBook(), createBook2()),pageable,2);

	    when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);

	    Page<BookResponseDTO> result = bookService.searchBooks(null, null, null, true, pageable);

	    assertEquals(2, result.getTotalElements());
	    
	    assertEquals("The Little Prince",result.getContent().get(0).getTitle());

	    assertEquals("Velpari",result.getContent().get(1).getTitle());
	    
	    assertEquals(4,result.getContent().get(0).getAvailableCopies());
	    
	    assertEquals(2,result.getContent().get(1).getAvailableCopies());

	    verify(bookRepository).findAll(any(Specification.class), eq(pageable));
	}
	
	
	@Test
	void shouldUpdateBookSuccessfully() {
		Long bookId = 1L;
		
		Book existingBook = createBook();
		
		BookRequestDTO request = createBookRequest();
		request.setTotalCopies(7);
		
		when(bookRepository.findById(bookId)).thenReturn(Optional.of(existingBook));
		
		when(bookRepository.existsByIsbnAndIdNot(request.getIsbn(), bookId)).thenReturn(false);
		
		when(bookRepository.save(existingBook)).thenReturn(existingBook);
		
		BookResponseDTO response = bookService.updateBook(bookId, request);
		
		assertEquals(7, existingBook.getTotalCopies());
		
		assertEquals(request.getTitle(), response.getTitle());
		
		assertEquals(request.getAuthor(), response.getAuthor());
		
		assertEquals(request.getIsbn(), response.getIsbn());
		
		assertEquals(request.getTotalCopies(), response.getTotalCopies());
		
		verify(bookRepository).findById(bookId);
		
		verify(bookRepository).existsByIsbnAndIdNot(request.getIsbn(), bookId);
		
		verify(bookRepository).save(existingBook);
	
	}
	
	@Test
	void shouldThrowDuplicateISBNWhenUpdating() {
		Long bookId = 2L;
		
		Book existingBook = createBook();
		
		BookRequestDTO request = createBookRequest();
		
		when(bookRepository.findById(bookId)).thenReturn(Optional.of(existingBook));
		
		when(bookRepository.existsByIsbnAndIdNot(request.getIsbn(), bookId)).thenReturn(true);
		
		DuplicateIsbnException exception = assertThrows(DuplicateIsbnException.class, () -> {
            bookService.updateBook(bookId, request);
		});
		
		assertEquals("Book already exists with ISBN: " + request.getIsbn(), exception.getMessage());
		
		verify(bookRepository).findById(bookId);
		
		verify(bookRepository).existsByIsbnAndIdNot(request.getIsbn(), bookId);
		
		verify(bookRepository, never()).save(any(Book.class));
	}
	
	@Test
	void shouldThrowBookNotFoundWhenUpdating() {
		Long bookId = 2L;
		
		BookRequestDTO request = createBookRequest();
		
		when(bookRepository.findById(bookId)).thenReturn(Optional.empty());
		
		BookNotFoundException exception = assertThrows(BookNotFoundException.class, () -> { bookService.updateBook(bookId, request);
		});
		
		assertEquals("Book not found with ID: "  + bookId ,  exception.getMessage());
		
		verify(bookRepository).findById(bookId);
		
		verify(bookRepository, never()).existsByIsbnAndIdNot(anyString(), anyLong());

		verify(bookRepository, never()).save(any(Book.class));
	}
	
	@Test
	void shouldDeleteBookSuccessfully() {
		Long bookId = 1L; 
		
		when(bookRepository.existsById(bookId)).thenReturn(true);
		
		bookService.deleteById(bookId);
		
		verify(bookRepository).existsById(bookId);
		
		verify(bookRepository).deleteById(bookId);
		
	}
	
	@Test
	void shouldThrowBookNotFoundWhenDeleting() {
		Long bookId = 1L; 
		
		when(bookRepository.existsById(bookId)).thenReturn(false);
		
		BookNotFoundException exception = assertThrows(BookNotFoundException.class, () -> { bookService.deleteById(bookId);
		});
		
		assertEquals("Book not found with ID: "  + bookId ,  exception.getMessage());
		
		verify(bookRepository).existsById(bookId);
		
		verify(bookRepository, never()).deleteById(anyLong());
		
	}

}
