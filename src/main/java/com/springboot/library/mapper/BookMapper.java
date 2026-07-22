package com.springboot.library.mapper;

import com.springboot.library.dto.book.BookRequestDTO;
import com.springboot.library.dto.book.BookResponseDTO;
import com.springboot.library.entity.Book;

public final class BookMapper {
	
	private BookMapper() { }
	
	public static Book toEntity(BookRequestDTO dto) {
		Book book = new Book();
		book.setTitle(dto.getTitle().trim());
		book.setAuthor(dto.getAuthor().trim());
		book.setIsbn(dto.getIsbn()!= null ? dto.getIsbn().trim() : null);
		book.setCategory(dto.getCategory());
		book.setType(dto.getType());
		book.setTotalCopies(dto.getTotalCopies());
		book.setAvailableCopies(dto.getTotalCopies());
		book.setPublisher(dto.getPublisher() != null ? dto.getPublisher().trim() : null);
		book.setPublishedYear(dto.getPublishedYear());
		book.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
		book.setCoverImageUrl(dto.getCoverImageUrl());
		return book;
		
	}
	
	public static BookResponseDTO toResponseDTO(Book book) {
		return new BookResponseDTO(
				book.getId(), 
				book.getTitle(),
				book.getAuthor(),
				book.getIsbn(),
				book.getCategory(),
				book.getType(),
				book.getTotalCopies(),
				book.getAvailableCopies(),
				book.getPublisher(),
				book.getPublishedYear(),
				book.getDescription(),
				book.getCoverImageUrl());
		
	}
	
	public static void updateEntityFromDTO(BookRequestDTO dto, Book book) {
		if(dto == null || book == null) return;
		book.setTitle(dto.getTitle().trim());
		book.setAuthor(dto.getAuthor().trim());
		book.setIsbn(dto.getIsbn() != null ? dto.getIsbn().trim() : null);
		book.setCategory(dto.getCategory());
		book.setType(dto.getType());
		book.setTotalCopies(dto.getTotalCopies());
		book.setPublisher(dto.getPublisher() != null ? dto.getPublisher().trim() : null);
		book.setPublishedYear(dto.getPublishedYear());
		book.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
		book.setCoverImageUrl(dto.getCoverImageUrl());
	}
	
	

}
