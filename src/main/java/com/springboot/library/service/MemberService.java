package com.springboot.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.MemberStatus;

public interface MemberService {
	
	MemberResponseDTO addMember(MemberRequestDTO request);
	
	Page<MemberResponseDTO> getAllMembers(Pageable pageable);
	
	MemberResponseDTO getMemberById(Long id);
	
	MemberResponseDTO updateMember(Long id, MemberRequestDTO request);
	
	MemberResponseDTO updateMemberStatus(Long id, MemberStatus status);
	
	void deleteById(Long id);
	
	Page<MemberResponseDTO> searchMembers(String keyword, MemberStatus status, Pageable pageable);

}
