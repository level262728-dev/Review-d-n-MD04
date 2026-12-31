package com.example.library.service.impl;

import com.example.library.dto.request.BookRequest;
import com.example.library.dto.response.BookResponse;
import com.example.library.entity.Book;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.BookMapper;
import com.example.library.repository.BookRepository;
import com.example.library.service.BookService;
import com.example.library.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final FileStorageService fileStorageService;

    @Override
    public Page<BookResponse> searchBooks(String keyword, Pageable pageable) {
        String normalizedKeyword = (keyword == null) ? null : keyword.trim();
        return bookRepository.searchBooks(normalizedKeyword, pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    public BookResponse getBookById(Long id) {
        Book book = findBookEntityById(id);
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        String normalizedIsbn = normalizeIsbn(request.getIsbn());
        request.setIsbn(normalizedIsbn);

        if (normalizedIsbn != null && bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateResourceException("ISBN đã tồn tại: " + normalizedIsbn);
        }

        Book book = bookMapper.toEntity(request);
        Book savedBook = bookRepository.save(book);
        return bookMapper.toResponse(savedBook);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book existingBook = findBookEntityById(id);

        String normalizedIsbn = normalizeIsbn(request.getIsbn());
        request.setIsbn(normalizedIsbn);

        if (normalizedIsbn != null && bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new DuplicateResourceException("ISBN đã tồn tại ở sách khác: " + normalizedIsbn);
        }

        bookMapper.updateEntity(existingBook, request);
        Book updatedBook = bookRepository.save(existingBook);
        return bookMapper.toResponse(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book existingBook = findBookEntityById(id);
        String coverImage = existingBook.getCoverImage();
        bookRepository.delete(existingBook);

        if (coverImage != null && !coverImage.isBlank()) {
            fileStorageService.deleteQuietly(coverImage);
        }
    }

    public Book findBookEntityById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sách với id: " + id));
    }

    @Override
    @Transactional
    public BookResponse uploadCoverImage(Long bookId, MultipartFile file) {
        Book book = findBookEntityById(bookId);
        String oldFilename = book.getCoverImage();

        String storedFilename = fileStorageService.storeCoverImage(file);
        book.setCoverImage(storedFilename);
        Book savedBook = bookRepository.save(book);

        if (oldFilename != null && !oldFilename.isBlank() && !oldFilename.equals(storedFilename)) {
            fileStorageService.deleteQuietly(oldFilename);
        }

        return bookMapper.toResponse(savedBook);
    }

    @Override
    public Resource getCoverImage(Long bookId) {
        Book book = findBookEntityById(bookId);
        if (book.getCoverImage() == null || book.getCoverImage().isBlank()) {
            throw new ResourceNotFoundException("Sách chưa có ảnh bìa với id: " + bookId);
        }
        return fileStorageService.loadAsResource(book.getCoverImage());
    }

    private String normalizeIsbn(String isbn) {
        if (isbn == null) {
            return null;
        }
        String trimmed = isbn.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}