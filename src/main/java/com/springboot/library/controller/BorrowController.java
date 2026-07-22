package com.springboot.library.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.library.dto.borrow.BorrowRequestDTO;
import com.springboot.library.dto.borrow.BorrowResponseDTO;
import com.springboot.library.entity.BorrowStatus;
import com.springboot.library.service.BorrowService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/borrows")
@Tag(name = "Borrows", description = "APIs for borrowing and returning books")
public class BorrowController {
	
	private final BorrowService borrowService;
	
	public BorrowController(BorrowService borrowService) {
		this.borrowService = borrowService;
	}
	
	@PostMapping
	@Operation(summary = "Borrow a book")
	public ResponseEntity<BorrowResponseDTO> borrowBook(@Valid @RequestBody BorrowRequestDTO request){
		return ResponseEntity.status(HttpStatus.CREATED).body(borrowService.borrowBook(request));
		
	}
	
	@PutMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book")
	public ResponseEntity<BorrowResponseDTO> returnBook(@PathVariable Long id){
		return ResponseEntity.ok(borrowService.returnBook(id));
	}
	
	@GetMapping
    @Operation(summary = "Get all borrow records")
	public ResponseEntity<Page<BorrowResponseDTO>> getAllBorrowBooks(Pageable pageable){
		return ResponseEntity.ok(borrowService.getAllBorrowRecords(pageable));
	}
	
	@GetMapping("/member/{memberId}")
    @Operation(summary = "Get borrow records by member")
	public ResponseEntity<Page<BorrowResponseDTO>> getBorrowsByMember(@PathVariable Long memberId, @RequestParam(required = false) BorrowStatus status, Pageable pageable){
		return ResponseEntity.ok(borrowService.getBorrowsByMember(memberId, status, pageable));
	}
	
	@GetMapping("/book/{bookId}")
    @Operation(summary = "Get borrow history by books")
	public ResponseEntity<Page<BorrowResponseDTO>> getBorrowsByBook(@PathVariable Long bookId, @RequestParam(required = false) BorrowStatus status, Pageable pageable){
		return ResponseEntity.ok(borrowService.getBorrowsByBook(bookId, status, pageable));
	}
	
	@GetMapping("/overdue")
    @Operation(summary = "Get all overdue borrow records")
    public ResponseEntity<List<BorrowResponseDTO>> getOverdueRecords() {
        return ResponseEntity.ok(borrowService.getOverdueRecords());
    }

    @PutMapping("/overdue")
    @Operation(summary = "Update overdue status for all borrowed records")
    public ResponseEntity<String> updateOverdueStatus() {
        borrowService.updateOverdueStatus();
        return ResponseEntity.ok(
            "Overdue status updated successfully");
    }


}
