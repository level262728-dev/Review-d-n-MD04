package com.example.library.mapper;

import com.example.library.dto.request.BookRequest;
import com.example.library.dto.response.BookResponse;
import com.example.library.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .publisher(request.getPublisher())
                .publishYear(request.getPublishYear())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();
    }

    public void updateEntity(Book book, BookRequest request) {
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());
        book.setPrice(request.getPrice());
        book.setQuantity(request.getQuantity());
    }

    public BookResponse toResponse(Book book) {
        String coverUrl = null;
        if (book.getCoverImage() != null && !book.getCoverImage().isBlank()) {
            coverUrl = "/api/v1/books/" + book.getId() + "/cover";
        }

        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .publisher(book.getPublisher())
                .publishYear(book.getPublishYear())
                .price(book.getPrice())
                .quantity(book.getQuantity())
                .coverUrl(coverUrl)
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }
}