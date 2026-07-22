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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.MemberStatus;
import com.springboot.library.service.MemberService;

@WebMvcTest(MemberController.class) 
class MemberControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockBean
	private MemberService memberService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	private final PageRequest pageable = PageRequest.of(0, 10);
	
	//Helper Methods
	
	private MemberRequestDTO createMemberRequest() {
		MemberRequestDTO request = new MemberRequestDTO();
		request.setFirstName("Kalieswari");
		request.setLastName("M");
		request.setEmail("kalies7878@gmail.com");
		request.setPhoneNumber("9878675645");
		return request;
	}
	
	private MemberResponseDTO createMemberResponse() {
		MemberResponseDTO response = new MemberResponseDTO();
		response.setId(1L);
		response.setFirstName("Kalieswari");
		response.setLastName("M");
		response.setEmail("kalies7878@gmail.com");
		response.setPhoneNumber("9878675645");
		response.setStatus(MemberStatus.ACTIVE);
		return response;
	}
	
	private Page<MemberResponseDTO> createMemberPage() {
	    return new PageImpl<>(List.of(createMemberResponse()), pageable, 1);
	}
	
	@Test
	void shouldAddMemberSuccessfully() throws Exception{
		
		MemberRequestDTO request = createMemberRequest();
		
		when(memberService.addMember(any(MemberRequestDTO.class))).thenReturn(createMemberResponse());
		
		mockMvc.perform(post("/members")
		        .contentType(MediaType.APPLICATION_JSON)
		        .content(objectMapper.writeValueAsString(request)))
		        .andExpect(status().isCreated())
		        .andExpect(jsonPath("$.id").value(1L))
		        .andExpect(jsonPath("$.firstName").value("Kalieswari"));
		
		verify(memberService).addMember(any(MemberRequestDTO.class));
		
	}
	
	@Test
	void shouldGetAllMembersSuccessfully_whenNoFiltersProvided() throws Exception {
		
				
		when(memberService.searchMembers(isNull(),isNull(),any(Pageable.class))).thenReturn(createMemberPage());
	
		mockMvc.perform(get("/members"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].firstName").value("Kalieswari"));
		
		verify(memberService).searchMembers(isNull(),isNull(),any(Pageable.class));
	}
	
	@Test
	void shouldGetAllMembersSuccessfully_whenKeywordProvided() throws Exception {
		
		when(memberService.searchMembers(eq("kal"),isNull(),any(Pageable.class))).thenReturn(createMemberPage());
	
		mockMvc.perform(get("/members")
				.param("keyword", "kal"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].firstName").value("Kalieswari"));
		
		verify(memberService).searchMembers(eq("kal"),isNull(),any(Pageable.class));
	}
	
	@Test
	void shouldGetAllMembersSuccessfully_whenAllFiltersProvided() throws Exception {
		
		when(memberService.searchMembers("kali", MemberStatus.ACTIVE, pageable)).thenReturn(createMemberPage());
	
		mockMvc.perform(get("/members")
				.param("keyword", "kali")
				.param("status", "ACTIVE")
				.param("page","0")
				.param("size","10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].lastName").value("M"));
		
		verify(memberService).searchMembers("kali", MemberStatus.ACTIVE, pageable);
	
	}
	
	@Test
	void shouldGetMemberByIdSuccessfully() throws Exception {
		
		Long memberId = 1L;

		when(memberService.getMemberById(memberId)).thenReturn(createMemberResponse());
		
		mockMvc.perform(get("/members/{id}", memberId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.firstName").value("Kalieswari"))
				.andExpect(jsonPath("$.email").value("kalies7878@gmail.com"));
		
		verify(memberService).getMemberById(memberId);
	}
	
	@Test
	void shouldUpdateMemberSuccessfully() throws Exception {
		
		Long memberId = 1L;
		
		MemberRequestDTO request = createMemberRequest();
		MemberResponseDTO response = createMemberResponse();
		response.setLastName("Masaiah");
		
		when(memberService.updateMember(eq(memberId),any(MemberRequestDTO.class))).thenReturn(response);
		
		mockMvc.perform(put("/members/{id}", memberId)
				.contentType(MediaType.APPLICATION_JSON)
		        .content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.firstName").value("Kalieswari"))
				.andExpect(jsonPath("$.lastName").value("Masaiah"));
		
		verify(memberService).updateMember(eq(memberId),any(MemberRequestDTO.class));
	}
	
	@Test
	void shouldDeleteMemberSuccessfully() throws Exception {
		
		Long memberId = 1L;
		
		mockMvc.perform(delete("/members/{id}", memberId))
				.andExpect(status().isNoContent());
		
		verify(memberService).deleteById(memberId);
		
	}

}
