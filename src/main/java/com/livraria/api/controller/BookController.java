package com.livraria.api.controller;

import com.livraria.api.model.Author;
import com.livraria.api.model.Book;
import com.livraria.api.model.Category;
import com.livraria.api.repository.AuthorRepository;
import com.livraria.api.repository.CategoryRepository;
import com.livraria.api.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    public BookController(BookService bookService, AuthorRepository authorRepository, CategoryRepository categoryRepository) {
        this.bookService = bookService;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public Page<Book> listAll(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(required = false) String title) {
        Pageable pageable = PageRequest.of(page, size);
        if (title != null && !title.trim().isEmpty()) {
            return bookService.searchByTitle(title, pageable);
        }
        return bookService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> findById(@PathVariable Long id) {
        return bookService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BookRequest request) {
        Optional<Author> authorOpt = Optional.empty();
        Optional<Category> categoryOpt = Optional.empty();

        if (request.getAuthorId() != null) {
            authorOpt = authorRepository.findById(request.getAuthorId());
            if (!authorOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Author not found");
            }
        }

        if (request.getCategoryId() != null) {
            categoryOpt = categoryRepository.findById(request.getCategoryId());
            if (!categoryOpt.isPresent()) {
                return ResponseEntity.badRequest().body("Category not found");
            }
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock() != null ? request.getStock() : 0);
        authorOpt.ifPresent(book::setAuthor);
        categoryOpt.ifPresent(book::setCategory);

        Book saved = bookService.save(book);
        return ResponseEntity.created(URI.create("/api/books/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody BookRequest request) {
        return bookService.findById(id)
                .map(existing -> {
                    if (request.getTitle() != null) existing.setTitle(request.getTitle());
                    if (request.getIsbn() != null) existing.setIsbn(request.getIsbn());
                    if (request.getPrice() != null) existing.setPrice(request.getPrice());
                    if (request.getStock() != null) existing.setStock(request.getStock());

                    if (request.getAuthorId() != null) {
                        Optional<Author> authorOpt = authorRepository.findById(request.getAuthorId());
                        if (!authorOpt.isPresent()) {
                            return ResponseEntity.badRequest().body("Author not found");
                        }
                        existing.setAuthor(authorOpt.get());
                    }

                    if (request.getCategoryId() != null) {
                        Optional<Category> categoryOpt = categoryRepository.findById(request.getCategoryId());
                        if (!categoryOpt.isPresent()) {
                            return ResponseEntity.badRequest().body("Category not found");
                        }
                        existing.setCategory(categoryOpt.get());
                    }

                    Book updated = bookService.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bookService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public static class BookRequest {
        private String title;
        private String isbn;
        private BigDecimal price;
        private Integer stock;
        private Long authorId;
        private Long categoryId;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getIsbn() {
            return isbn;
        }

        public void setIsbn(String isbn) {
            this.isbn = isbn;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public Integer getStock() {
            return stock;
        }

        public void setStock(Integer stock) {
            this.stock = stock;
        }

        public Long getAuthorId() {
            return authorId;
        }

        public void setAuthorId(Long authorId) {
            this.authorId = authorId;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }
    }
}
