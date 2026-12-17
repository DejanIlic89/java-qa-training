package com.training.api.invoices;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {
    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Invoice> create(@Valid @RequestBody InvoiceInput input) {
        Invoice invoice = service.create(input);
        return ResponseEntity.created(URI.create("/invoices/" + invoice.id())).body(invoice);
    }

    @GetMapping("/{id}")
    public Invoice get(@PathVariable long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}")
    public Invoice patch(@PathVariable long id, @RequestBody JsonNode patch) {
        return service.patch(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
