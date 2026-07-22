package com.springboot.library.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.library.dto.member.MemberRequestDTO;
import com.springboot.library.dto.member.MemberResponseDTO;
import com.springboot.library.entity.MemberStatus;
import com.springboot.library.service.MemberService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/members")
@Tag(name = "Members", description = "APIs for managing members")
public class MemberController {
	
	private final MemberService memberService;
	
	public MemberController(MemberService memberService) {
		this.memberService = memberService;
	}
	
	@PostMapping
	@Operation(summary = "Add a new member")
	public ResponseEntity<MemberResponseDTO> addMember(@Valid @RequestBody MemberRequestDTO request){
		return ResponseEntity.status(HttpStatus.CREATED).body(memberService.addMember(request));
	}
	
	@GetMapping
	@Operation(summary = "Get all members with optional " + " search and filters")
	public ResponseEntity<Page<MemberResponseDTO>> getAllMembers(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) MemberStatus status, Pageable pageable){
		return ResponseEntity.ok(memberService.searchMembers(keyword, status, pageable));
	}
	
	@GetMapping("/{id}")
	@Operation(summary = "Get a member by ID")
	public ResponseEntity<MemberResponseDTO> getMemberById(@PathVariable Long id){
		return ResponseEntity.ok(memberService.getMemberById(id));
	}
	
	@PutMapping("/{id}")
	@Operation(summary = "Update a member by ID")
	public ResponseEntity<MemberResponseDTO> updateMember(@PathVariable Long id, @Valid @RequestBody MemberRequestDTO request){
		return ResponseEntity.ok(memberService.updateMember(id, request));
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a member by ID")
	public ResponseEntity<Void> deleteMember(@PathVariable Long id){
		memberService.deleteById(id);
		return ResponseEntity.noContent().build();
	}
	
	@PatchMapping("/{id}/status")
    @Operation(summary =
        "Update member status " +
        "(ACTIVE/INACTIVE/SUSPENDED)")
	public ResponseEntity<MemberResponseDTO> updateStatus(@PathVariable Long id, @RequestParam MemberStatus status){
		return ResponseEntity.ok(memberService.updateMemberStatus(id, status));
	}

}
