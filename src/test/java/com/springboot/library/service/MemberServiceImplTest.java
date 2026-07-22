package com.springboot.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.Member;
import com.springboot.library.exception.DuplicateEmailException;
import com.springboot.library.exception.MemberNotFoundException;
import com.springboot.library.repositories.MemberRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {
	
	@Mock
	private MemberRepository memberRepository;
	
	@InjectMocks
	private MemberServiceImpl memberService;
	
	// Helper methods
	
	private MemberRequestDTO createMemberRequest() {
	    MemberRequestDTO request = new MemberRequestDTO();
	    request.setFirstName("Kalieswari");
	    request.setLastName("M");
	    request.setEmail("kalies7878@gmail.com");
	    request.setPhoneNumber("9878675645");
	    return request;
	}
	
	private Member createMember() {
	    Member member = new Member();
	    member.setId(1L);
	    member.setFirstName("Kalieswari");
	    member.setLastName("M");
	    member.setEmail("kalies7878@gmail.com");
	    member.setPhoneNumber("9878675645");
	    return member;
	}
	
	@Test
	void shouldAddMemberSuccessfully() {
		
		MemberRequestDTO request = createMemberRequest();
		
		Member member = createMember();
		
		when(memberRepository.existsByEmail(request.getEmail().trim().toLowerCase())).thenReturn(false);
		
		when(memberRepository.save(any(Member.class))).thenReturn(member);
		
		MemberResponseDTO response = memberService.addMember(request);
		
		assertEquals(member.getFirstName(), response.getFirstName());
		
		assertEquals(member.getEmail(), response.getEmail());
		
		assertEquals(member.getPhoneNumber(), response.getPhoneNumber());
		
		verify(memberRepository).save(any(Member.class));
		
		verify(memberRepository).existsByEmail(request.getEmail().trim().toLowerCase());
	}
	
	@Test
	void shouldThrowDuplicateEmailException() {
		MemberRequestDTO request = createMemberRequest();
		
		when(memberRepository.existsByEmail(request.getEmail().trim().toLowerCase())).thenReturn(true);
		
		DuplicateEmailException exception = assertThrows(DuplicateEmailException.class, () -> {
            memberService.addMember(request);
		});
		
		assertEquals("Member already exists " + "with email: " + request.getEmail(), exception.getMessage());
		
		verify(memberRepository).existsByEmail(request.getEmail().trim().toLowerCase());
		
		verify(memberRepository, never()).save(any(Member.class));
	}
	
	@Test
	void shouldGetMemberByIdSuccessfully() {
		Long memberId = 1L;
		
		Member member = createMember();
		
		when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));
		
		MemberResponseDTO response = memberService.getMemberById(memberId);
		
		assertEquals(member.getFirstName(), response.getFirstName());
		
		assertEquals(member.getEmail(), response.getEmail());
		
		verify(memberRepository).findById(memberId);
		
	}
	
	@Test
	void shouldThrowMemberNotFoundException() {
		Long memberId = 1L;
		
		when(memberRepository.findById(memberId)).thenReturn(Optional.empty());
		
		MemberNotFoundException exception = assertThrows(MemberNotFoundException.class, () -> { memberService.getMemberById(memberId);
		});
		
		assertEquals("Member is not found with ID: "  + memberId ,  exception.getMessage());
		
		verify(memberRepository).findById(memberId);
		
	}
	
	@Test
	void shouldUpdateMemberSuccessfully() {
		
		Long memberId = 1L;
		
		Member existingMember = createMember();

		MemberRequestDTO request = createMemberRequest();
		request.setEmail("lalith0222@gmail.com");
		
		when(memberRepository.findById(memberId)).thenReturn(Optional.of(existingMember));
		
		when(memberRepository.existsByEmailAndIdNot(request.getEmail(), memberId)).thenReturn(false);
		
		when(memberRepository.save(any(Member.class))).thenReturn(existingMember);
		
		MemberResponseDTO response = memberService.updateMember(memberId, request);
		
		assertEquals(request.getEmail(), existingMember.getEmail());
		
		assertEquals(request.getFirstName(), response.getFirstName());
		
		assertEquals(request.getEmail(), response.getEmail());
		
		verify(memberRepository).findById(memberId);
		
		verify(memberRepository).existsByEmailAndIdNot(request.getEmail(), memberId);
		
		verify(memberRepository).save(any(Member.class));
		
	}
	
	@Test
	void shouldThrowMemberNotFoundWhenUpdating() {
		
		Long memberId = 2L;
		
		MemberRequestDTO request = createMemberRequest();
		
		when(memberRepository.findById(memberId)).thenReturn(Optional.empty());
		
		MemberNotFoundException exception = assertThrows(MemberNotFoundException.class, () -> { memberService.updateMember(memberId, request);
		});
		
		assertEquals("Member is not found with ID: "  + memberId ,  exception.getMessage());
		
		verify(memberRepository).findById(memberId);
		
		verify(memberRepository, never()).existsByEmailAndIdNot(request.getEmail(), memberId);

		verify(memberRepository, never()).save(any(Member.class));
	}
	
	@Test
	void shouldThrowDuplicateEmailExceptionWhenUpdating() {

	    Long memberId = 1L;

	    Member existingMember = createMember();

	    MemberRequestDTO request = createMemberRequest();
	    request.setEmail("duplicate@gmail.com");

	    when(memberRepository.findById(memberId)).thenReturn(Optional.of(existingMember));

	    when(memberRepository.existsByEmailAndIdNot(request.getEmail(), memberId)).thenReturn(true);

	    DuplicateEmailException exception = assertThrows(DuplicateEmailException.class,() -> memberService.updateMember(memberId, request));

	    assertEquals("Member already exists with email: " + request.getEmail(),exception.getMessage());

	    verify(memberRepository).findById(memberId);
	    verify(memberRepository).existsByEmailAndIdNot(request.getEmail(), memberId);

	    verify(memberRepository, never()).save(any(Member.class));
	}
	
	@Test
	void shouldDeleteMemberSuccessfully() {
		
		Long memberId = 1L;
		
		when(memberRepository.existsById(memberId)).thenReturn(true);
		
		memberService.deleteById(memberId);
		
		verify(memberRepository).existsById(memberId);
		
		verify(memberRepository).deleteById(memberId);
	}
	
	@Test
	void shouldThrowMemberNotFoundWhenDeleting() {
		Long memberId = 1L; 
		
		when(memberRepository.existsById(memberId)).thenReturn(false);
		
		MemberNotFoundException exception = assertThrows(MemberNotFoundException.class, () -> { memberService.deleteById(memberId);
		});
		
		assertEquals("Member is not found with ID: "  + memberId ,  exception.getMessage());
		
		verify(memberRepository).existsById(memberId);
		
		verify(memberRepository, never()).deleteById(anyLong());
		
	}

}
