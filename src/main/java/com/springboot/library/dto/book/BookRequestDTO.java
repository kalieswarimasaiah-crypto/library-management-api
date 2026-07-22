package com.springboot.library.dto.book;

import com.springboot.library.entity.BookCategory;
import com.springboot.library.entity.BookType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookRequestDTO {
	
	@NotBlank(message = "Title is required")
	@Size(max = 255,
	        message = "Title cannot exceed 255 characters")
	private String title;
	
	@NotBlank(message = "Author is required")
	@Size(max = 100,
		    message = "Author cannot exceed 100 characters") 
	private String author;
	
	@Size(max = 20,
		    message = "ISBN cannot exceed 20 characters") 
	private String isbn;
	
	@NotNull(message = "Category is required")
	private BookCategory category;
	
	@NotNull(message = "Type is required")
	private BookType type;
	
	@NotNull(message = "Total copies is required")
	@Min(value = 0, message = "Total copies cannot be negative")
	private Integer totalCopies;
	
	@Size(max = 100, message = "Publisher cannot exceed 100 characters")
	private String publisher;
	
	@Min(value = 1, message = "Published year must be valid")
	private Integer publishedYear;
	
	@Size(max = 500, message = "Description cannot exceed 500 characters")
	private String description;
	
	private String coverImageUrl;
	
	public BookRequestDTO() { }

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
