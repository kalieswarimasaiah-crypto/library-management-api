package com.springboot.library.dto.book;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookResponseDTO {
	
	private Long id;
	private String title;
	private String author;
	private String isbn;
	private BookCategory category;
	private BookType type;
	private Integer totalCopies;
	private Integer availableCopies;
	private String publisher;
	private Integer publishedYear;
	private String description;
	private String coverImageUrl;
	
	public BookResponseDTO() { }
	
	public BookResponseDTO(Long id, String title, String author, String isbn,
							BookCategory category, BookType type, Integer totalCopies,
							Integer availableCopies, String publisher, Integer publishedYear,
							String description, String coverImageUrl) {
		this.id = id;
		this.title = title;
		this.author = author;
		this.isbn = isbn;
		this.category = category;
		this.type = type;
		this.totalCopies = totalCopies;
		this.availableCopies = availableCopies;
		this.publisher = publisher;
		this.publishedYear = publishedYear;
		this.description = description;
		this.coverImageUrl = coverImageUrl;
				
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public BookCategory getCategory() {
		return category;
	}

	public void setCategory(BookCategory category) {
		this.category = category;
	}

	public BookType getType() {
		return type;
	}

	public void setType(BookType type) {
		this.type = type;
	}

	public Integer getTotalCopies() {
		return totalCopies;
	}

	public void setTotalCopies(Integer totalCopies) {
		this.totalCopies = totalCopies;
	}

	public Integer getAvailableCopies() {
		return availableCopies;
	}

	public void setAvailableCopies(Integer availableCopies) {
		this.availableCopies = availableCopies;
	}

	public String getPublisher() {
		return publisher;
	}

	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	public Integer getPublishedYear() {
		return publishedYear;
	}

	public void setPublishedYear(Integer publishedYear) {
		this.publishedYear = publishedYear;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCoverImageUrl() {
		return coverImageUrl;
	}

	public void setCoverImageUrl(String coverImageUrl) {
		this.coverImageUrl = coverImageUrl;
	}
	
	
	

}
