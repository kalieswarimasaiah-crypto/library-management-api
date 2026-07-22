package com.springboot.library.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;
import com.springboot.library.service.BookService;

@WebMvcTest(BookController.class)
class BookControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockBean
	private BookService bookService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	private final Pageable pageable = PageRequest.of(0,10);
	
	// Helper methods
	private BookRequestDTO createBookRequest() {
	    BookRequestDTO request = new BookRequestDTO();
	    request.setTitle("Ponniyin Selvan");
	    request.setAuthor("Kalki Krishnamurthy");
	    request.setIsbn("978-0156012195");
	    request.setCategory(BookCategory.TAMIL_LITERATURE);
	    request.setType(BookType.PHYSICAL);
	    request.setTotalCopies(3);
	    request.setPublisher("Vikatan");
	    request.setPublishedYear(1955);
	    request.setDescription("Epic Tamil historical novel");
	    return request;
	}
	
	private BookResponseDTO createBookResponse() {
	    BookResponseDTO response = new BookResponseDTO();
	    response.setId(1L);
	    response.setTitle("Ponniyin Selvan");
		response.setAuthor("Kalki Krishnamurthy");
		response.setIsbn("978-0156012195");
		response.setCategory(BookCategory.TAMIL_LITERATURE);
		response.setType(BookType.PHYSICAL);
		response.setTotalCopies(3);
		response.setPublisher("Vikatan");
		response.setPublishedYear(1955);
		response.setDescription("Epic Tamil historical novel");
	    return response;
	}
	
	private Page<BookResponseDTO> createBookPage() {
	    return new PageImpl<>(List.of(createBookResponse()), pageable, 1);
	}
	
	@Test
	void shouldAddBookSuccessfully() throws Exception{
		
		BookRequestDTO request = createBookRequest();
		
		when(bookService.addBook(any(BookRequestDTO.class))).thenReturn(createBookResponse());
		
		mockMvc.perform(post("/books")
		        .contentType(MediaType.APPLICATION_JSON)
		        .content(objectMapper.writeValueAsString(request)))
		        .andExpect(status().isCreated())
		        .andExpect(jsonPath("$.id").value(1L))
		        .andExpect(jsonPath("$.title").value("Ponniyin Selvan"));
		
		verify(bookService).addBook(any(BookRequestDTO.class));
		
	}
	
	@Test
	void shouldGetAllBooksSuccessfully_whenNoFiltersProvided() throws Exception {
		
		when(bookService.searchBooks(isNull(),isNull(),isNull(),isNull(),any(Pageable.class))).thenReturn(createBookPage());
	
		mockMvc.perform(get("/books"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Ponniyin Selvan"));
		
		verify(bookService).searchBooks(isNull(),isNull(),isNull(),isNull(),any(Pageable.class));
	}
	
	@Test
	void shouldGetAllBooksSuccessfully_whenKeywordProvided() throws Exception {
		
		when(bookService.searchBooks(eq("ponni"),isNull(),isNull(),isNull(),any(Pageable.class))).thenReturn(createBookPage());
	
		mockMvc.perform(get("/books")
				.param("keyword", "ponni"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Ponniyin Selvan"));
		
		verify(bookService).searchBooks(eq("ponni"),isNull(),isNull(),isNull(),any(Pageable.class));
	}
	
	@Test
	void shouldGetAllBooksSuccessfully_whenAllFiltersProvided() throws Exception {
		
		when(bookService.searchBooks("ponni", BookCategory.TAMIL_LITERATURE, BookType.PHYSICAL, true, pageable)).thenReturn(createBookPage());
	
		mockMvc.perform(get("/books")
				.param("keyword", "ponni")
				.param("category", "TAMIL_LITERATURE")
				.param("type", "PHYSICAL")
				.param("availableOnly", "true")
				.param("page","0")
				.param("size","10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Ponniyin Selvan"));
		
		verify(bookService).searchBooks("ponni",BookCategory.TAMIL_LITERATURE,BookType.PHYSICAL,true,pageable);
	
	}
	
	@Test
	void shouldGetBookByIdSuccessfully() throws Exception {
		
		Long bookId = 1L;

		when(bookService.getBookById(bookId)).thenReturn(createBookResponse());
		
		mockMvc.perform(get("/books/{id}", bookId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Ponniyin Selvan"))
				.andExpect(jsonPath("$.author").value("Kalki Krishnamurthy"));
		
		verify(bookService).getBookById(bookId);
	}
	
	@Test
	void shouldUpdateBookSuccessfully() throws Exception {
		
		Long bookId = 1L;
		
		BookRequestDTO request = createBookRequest();
		
		BookResponseDTO response = createBookResponse();
		response.setTotalCopies(5);
		
		when(bookService.updateBook(eq(bookId),any(BookRequestDTO.class))).thenReturn(response);
		
		mockMvc.perform(put("/books/{id}", bookId)
				.contentType(MediaType.APPLICATION_JSON)
		        .content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Ponniyin Selvan"))
				.andExpect(jsonPath("$.author").value("Kalki Krishnamurthy"))
				.andExpect(jsonPath("$.totalCopies").value(5));
		
		verify(bookService).updateBook(eq(bookId),any(BookRequestDTO.class));
	}
	
	@Test
	void shouldDeleteBookSuccessfully() throws Exception {
		
		Long bookId = 1L;
		
		mockMvc.perform(delete("/books/{id}", bookId))
				.andExpect(status().isNoContent());
		
		verify(bookService).deleteById(bookId);
		
	}

}
