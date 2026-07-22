package com.springboot.library.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.library.entity.Member;
import com.springboot.library.entity.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long>{
	
	// Check duplicate email
	boolean existsByEmail(String email);
	boolean existsByEmailAndIdNot(String email, Long id);
	
	// Search by name
	Page<Member> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
			String firstName, String lastName, Pageable pageable);
	
	// Filter by status
	Page<Member> findByStatus(MemberStatus status, Pageable pageable);
	
	// Find by email
	Optional<Member> findByEmail(String email);
	

}
