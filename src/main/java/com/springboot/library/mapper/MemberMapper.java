package com.springboot.library.mapper;

import java.time.LocalDate;

import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.Member;
import com.springboot.library.entity.MemberStatus;

public final class MemberMapper {
	
	private MemberMapper() { }
	
	public static Member toEntity(MemberRequestDTO dto) {
		Member member = new Member();
		member.setFirstName(dto.getFirstName().trim());
		member.setLastName(dto.getLastName().trim());
		member.setEmail(dto.getEmail().trim().toLowerCase());
		member.setPhoneNumber(dto.getPhoneNumber());
		member.setMembershipDate(LocalDate.now());
		member.setStatus(MemberStatus.ACTIVE);
		return member;
		
	}
	
	public static MemberResponseDTO toResponseDTO(Member member) {
		return new MemberResponseDTO(
				member.getId(),
				member.getFirstName(),
				member.getLastName(),
				member.getEmail(),
				member.getPhoneNumber(),
				member.getMembershipDate(),
				member.getStatus());
	}
	
	public static void updateEntityFromDTO(MemberRequestDTO dto, Member member) {
		if(dto == null || member == null) return;
		
		member.setFirstName(dto.getFirstName().trim());
		member.setLastName(dto.getLastName().trim());
		member.setEmail(dto.getEmail().trim().toLowerCase());
		member.setPhoneNumber(dto.getPhoneNumber());
		}

}
