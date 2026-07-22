package com.springboot.library.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.Member;
import com.springboot.library.entity.MemberStatus;
import com.springboot.library.exception.DuplicateEmailException;
import com.springboot.library.exception.MemberNotFoundException;
import com.springboot.library.mapper.MemberMapper;
import com.springboot.library.repositories.MemberRepository;

@Service
public class MemberServiceImpl implements MemberService {
	
	private final MemberRepository memberRepository;
	
	public MemberServiceImpl(MemberRepository memberRepository) {
		this.memberRepository = memberRepository;
	}

	@Override
	@Transactional
	public MemberResponseDTO addMember(MemberRequestDTO request) {
		if(memberRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
			throw new DuplicateEmailException("Member already exists " + "with email: " + request.getEmail());
		}
		Member member = MemberMapper.toEntity(request);
		Member savedMember = memberRepository.save(member);
		return MemberMapper.toResponseDTO(savedMember);
	}

	@Override
	public Page<MemberResponseDTO> getAllMembers(Pageable pageable) {
		return memberRepository.findAll(pageable).map(MemberMapper::toResponseDTO);
	}

	@Override
	public MemberResponseDTO getMemberById(Long id) {
		Member member = memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException("Member is not found with ID: " + id));
		return MemberMapper.toResponseDTO(member);
	}

	@Override
	@Transactional
	public MemberResponseDTO updateMember(Long id, MemberRequestDTO request) {
		Member existing = memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException("Member is not found with ID: " + id));
		
		// Duplicate email 
		if(memberRepository.existsByEmailAndIdNot(request.getEmail().trim().toLowerCase(), id)) {
			throw new DuplicateEmailException("Member already exists " + "with email: " + request.getEmail());
		}
		
		MemberMapper.updateEntityFromDTO(request, existing);
		Member updatedMember = memberRepository.save(existing);
		return MemberMapper.toResponseDTO(updatedMember);
	}

	@Override
	@Transactional
	public MemberResponseDTO updateMemberStatus(Long id, MemberStatus status) {
		Member existing = memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException("Member is not found with ID: " + id));
		existing.setStatus(status);
		Member updated = memberRepository.save(existing);
		return MemberMapper.toResponseDTO(updated);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if(!memberRepository.existsById(id)) {
			throw new MemberNotFoundException("Member is not found with ID: " +id);
		}
		memberRepository.deleteById(id);
	}

	@Override
	public Page<MemberResponseDTO> searchMembers(String keyword, MemberStatus status, Pageable pageable) {
		//keyword search
		if(keyword != null && !keyword.trim().isEmpty()) {
			String trimmed = keyword.trim();
			return memberRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(trimmed, trimmed, pageable).map(MemberMapper::toResponseDTO);
		}
		
		// status search
		if(status != null) {
			return memberRepository.findByStatus(status, pageable).map(MemberMapper::toResponseDTO);
		}
		return memberRepository.findAll(pageable).map(MemberMapper::toResponseDTO);
	}
	
	
	
	

}
