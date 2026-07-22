package com.springboot.library.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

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
import com.springboot.library.dto.borrow.BorrowRequestDTO;
import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.BorrowStatus;
import com.springboot.library.service.BorrowService;

@WebMvcTest(BorrowController.class)
class BorrowControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockBean
	private BorrowService borrowService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	private final Pageable pageable = PageRequest.of(0, 10);
	
	//Helper methods
	
	private BorrowRequestDTO createBorrowRequest() {
		BorrowRequestDTO request = new BorrowRequestDTO();
		request.setBookId(1L);
		request.setMemberId(1L);
		return request;
	}
	
	private BorrowResponseDTO createBorrowedRecord() {
		BorrowResponseDTO response = new BorrowResponseDTO();
		response.setId(1L);
		response.setBookId(1L);
		response.setBookTitle("Small Things Like These");
		response.setBookAuthor("Claire Keegan");
		response.setMemberId(1L);
		response.setMemberName("Lalith C");
		response.setStatus(BorrowStatus.BORROWED);
		response.setBorrowDate(LocalDate.now());
		response.setDueDate(LocalDate.now().plusDays(14));
		return response;
	}
	
	private BorrowResponseDTO createReturnedRecord() {
		BorrowResponseDTO response = new BorrowResponseDTO();
		response.setId(2L);
		response.setBookId(2L);
		response.setBookTitle("A man called Ove");
		response.setBookAuthor("Fedrick Backman");
		response.setMemberId(1L);
		response.setMemberName("Lalith C");
		response.setStatus(BorrowStatus.RETURNED);
		return response;
	}
	
	private BorrowResponseDTO createReturnedRecordForSecondMember() {
		BorrowResponseDTO response = new BorrowResponseDTO();
		response.setId(3L);
		response.setBookId(1L);
		response.setBookTitle("Small Things Like These");
		response.setBookAuthor("Claire Keegan");
		response.setMemberId(2L);
		response.setMemberName("Kalies M");
		response.setStatus(BorrowStatus.RETURNED);
		return response;
	}
	
	@Test
	void shouldBorrowBookSuccessfully() throws Exception {
		BorrowRequestDTO request = createBorrowRequest();
		
		when(borrowService.borrowBook(any(BorrowRequestDTO.class))).thenReturn(createBorrowedRecord());
		
		mockMvc.perform(post("/borrows")
		        .contentType(MediaType.APPLICATION_JSON)
		        .content(objectMapper.writeValueAsString(request)))
		        .andExpect(status().isCreated())
		        .andExpect(jsonPath("$.id").value(1))
		        .andExpect(jsonPath("$.bookTitle").value("Small Things Like These"))
		        .andExpect(jsonPath("$.memberName").value("Lalith C"))
		        .andExpect(jsonPath("$.status").value("BORROWED"));
		
		verify(borrowService).borrowBook(any(BorrowRequestDTO.class));
		
	}
	
	@Test
	void shouldReturnBookSuccessfully() throws Exception {
		Long borrowId = 1L;
		
		BorrowResponseDTO response = createBorrowedRecord();
		response.setStatus(BorrowStatus.RETURNED);
		
		when(borrowService.returnBook(borrowId)).thenReturn(response);
		
		mockMvc.perform(put("/borrows/{id}/return", borrowId))
				.andExpect(status().isOk())
		        .andExpect(jsonPath("$.id").value(1))
		        .andExpect(jsonPath("$.bookTitle").value("Small Things Like These"))
		        .andExpect(jsonPath("$.memberName").value("Lalith C"))
		        .andExpect(jsonPath("$.status").value("RETURNED"));
		
		verify(borrowService).returnBook(borrowId);
		
	}
	
	@Test
	void shouldGetAllBorrowRecordsSuccessfully() throws Exception {
		
		Page<BorrowResponseDTO> page = new PageImpl<>(List.of(createBorrowedRecord(), createReturnedRecord()), pageable, 2);
		
		when(borrowService.getAllBorrowRecords(any(Pageable.class))).thenReturn(page);
		
		mockMvc.perform(get("/borrows"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].bookTitle").value("Small Things Like These"))
		        .andExpect(jsonPath("$.content[0].memberName").value("Lalith C"))
		        .andExpect(jsonPath("$.content[0].status").value("BORROWED"))
		        
		        .andExpect(jsonPath("$.content[1].id").value(2))
				.andExpect(jsonPath("$.content[1].bookTitle").value("A man called Ove"))
		        .andExpect(jsonPath("$.content[1].memberName").value("Lalith C"))
		        .andExpect(jsonPath("$.content[1].status").value("RETURNED"))
				
		        .andExpect(jsonPath("$.totalElements").value(2));
		
		verify(borrowService).getAllBorrowRecords(any(Pageable.class));
	}
	
	
	@Test
	void shouldGetBorrowsByMemberSuccessfully() throws Exception {
		
		Long memberId = 1L;
		
		Page<BorrowResponseDTO> page = new PageImpl<>(List.of(createBorrowedRecord(), createReturnedRecord()), pageable, 2);
		
		when(borrowService.getBorrowsByMember(eq(memberId), isNull(), any(Pageable.class))).thenReturn(page);
		
		mockMvc.perform(get("/borrows/member/{memberId}", memberId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$.content[0].memberName").value("Lalith C"))
				.andExpect(jsonPath("$.content[0].status").value("BORROWED"))
		
				.andExpect(jsonPath("$.content[1].id").value(2))
				.andExpect(jsonPath("$.content[1].bookTitle").value("A man called Ove"))
				.andExpect(jsonPath("$.content[1].memberName").value("Lalith C"))
				.andExpect(jsonPath("$.content[1].status").value("RETURNED"));
		
		verify(borrowService).getBorrowsByMember(eq(memberId), isNull(), any(Pageable.class));
	}

	@Test
	void shouldGetBorrowsByMemberSuccessfullyWhenStatusProvided() throws Exception {
		
		Long memberId = 1L;
		
		Page<BorrowResponseDTO> page = new PageImpl<>(List.of(createBorrowedRecord()), pageable, 1);
		
		when(borrowService.getBorrowsByMember(eq(memberId), eq(BorrowStatus.BORROWED), any(Pageable.class))).thenReturn(page);
		
		mockMvc.perform(get("/borrows/member/{memberId}", memberId)
				.param("status", "BORROWED")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$.content[0].memberName").value("Lalith C"))
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].status").value("BORROWED"));
		
		verify(borrowService).getBorrowsByMember(eq(memberId), eq(BorrowStatus.BORROWED), any(Pageable.class));
	}
	
	@Test
	void shouldGetBorrowsByBookSuccessfully() throws Exception {
		
		Long bookId = 1L;
		
		Page<BorrowResponseDTO> page = new PageImpl<>(List.of(createBorrowedRecord(), createReturnedRecordForSecondMember()), pageable, 2);
		
		when(borrowService.getBorrowsByBook(eq(bookId), isNull(), any(Pageable.class))).thenReturn(page);
		
		mockMvc.perform(get("/borrows/book/{bookId}", bookId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$.content[0].memberName").value("Lalith C"))
				.andExpect(jsonPath("$.content[0].status").value("BORROWED"))
		
				.andExpect(jsonPath("$.content[1].id").value(3))
				.andExpect(jsonPath("$.content[1].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$.content[1].memberName").value("Kalies M"))
				.andExpect(jsonPath("$.content[1].status").value("RETURNED"));
		
		verify(borrowService).getBorrowsByBook(eq(bookId), isNull(), any(Pageable.class));
	}

	@Test
	void shouldGetBorrowsByBookSuccessfullyWhenStatusProvided() throws Exception {
		
		Long bookId = 1L;
		
		Page<BorrowResponseDTO> page = new PageImpl<>(List.of(createBorrowedRecord()), pageable, 1);
		
		when(borrowService.getBorrowsByBook(eq(bookId), eq(BorrowStatus.BORROWED), any(Pageable.class))).thenReturn(page);
		
		mockMvc.perform(get("/borrows/book/{bookId}", bookId)
				.param("status", "BORROWED")
				.param("page", "0")
				.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$.content[0].memberName").value("Lalith C"))
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].status").value("BORROWED"));
		
		verify(borrowService).getBorrowsByBook(eq(bookId), eq(BorrowStatus.BORROWED), any(Pageable.class));
	}
	
	@Test
	void shouldGetOverdueRecordsSuccessfully() throws Exception {
		BorrowResponseDTO overdueBorrow = createBorrowedRecord();
		overdueBorrow.setDueDate(LocalDate.now().minusDays(2));
		overdueBorrow.setStatus(BorrowStatus.OVERDUE);
		
		BorrowResponseDTO overdueReturned = createReturnedRecord();
		overdueReturned.setDueDate(LocalDate.now().minusDays(5));
		overdueReturned.setStatus(BorrowStatus.OVERDUE);
		
		List<BorrowResponseDTO> response = List.of(overdueBorrow, overdueReturned);
		
		when(borrowService.getOverdueRecords()).thenReturn(response);
		
		mockMvc.perform(get("/borrows/overdue"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].bookTitle").value("Small Things Like These"))
				.andExpect(jsonPath("$[0].memberName").value("Lalith C"))
				.andExpect(jsonPath("$[0].status").value("OVERDUE"))
				
				.andExpect(jsonPath("$[1].id").value(2))
				.andExpect(jsonPath("$[1].bookTitle").value("A man called Ove"))
				.andExpect(jsonPath("$[1].memberName").value("Lalith C"))
				.andExpect(jsonPath("$[1].status").value("OVERDUE"))
				
				.andExpect(jsonPath("$.length()").value(2));
		
		verify(borrowService).getOverdueRecords();
				
	}
	
	@Test
	void shouldUpdateOverdueStatusSuccessfully() throws Exception {
		
		mockMvc.perform(put("/borrows/overdue"))
				.andExpect(status().isOk())
				.andExpect(content().string("Overdue status updated successfully"));
				
		verify(borrowService).updateOverdueStatus();
				
	}


}
