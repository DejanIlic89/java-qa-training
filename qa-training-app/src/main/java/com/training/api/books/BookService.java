package com.training.api.books;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Book create(BookInput input) {
        return repository.save(new Book(input.title(), input.author(), input.price()));
    }

    public Book get(long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Book> list() {
        return repository.findAll();
    }

    public void delete(long id) {
        repository.delete(get(id));
    }
}
