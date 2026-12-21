package com.training.api.invoices;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InvoiceService {
    // Deliberately in-memory; this is a training API, not the actual bexio implementation.
    private final ConcurrentMap<Long, Invoice> data = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    private static void validDate(String date) {
        try {
            LocalDate.parse(date);
        } catch (RuntimeException e) {
            throw bad("Invalid invoice date");
        }
    }

    private static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private static ResponseStatusException bad(String s) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, s);
    }

    public Invoice create(InvoiceInput input) {
        validDate(input.invoiceDate());
        long id = ids.incrementAndGet();
        Invoice i =
                new Invoice(
                        id,
                        input.contactId() == null ? 12345L : input.contactId(),
                        input.invoiceDate(),
                        input.positions(),
                        input.total(),
                        input.currency(),
                        input.email());
        data.put(id, i);
        return i;
    }

    public Invoice get(long id) {
        Invoice i = data.get(id);
        if (i == null) throw missing();
        return i;
    }

    public Invoice patch(long id, JsonNode patch) {
        if (!patch.isObject() || patch.isEmpty()) throw bad("Expected non-empty object");
        patch.fieldNames()
                .forEachRemaining(
                        k -> {
                            if (!java.util.Set.of("total", "currency", "invoice_date").contains(k))
                                throw bad("Unsupported field: " + k);
                        });
        return data.compute(
                id,
                (key, old) -> {
                    if (old == null) throw missing();
                    if (patch.has("total")
                            && (!patch.get("total").isNumber()
                                    || patch.get("total").decimalValue().signum() <= 0))
                        throw bad("Invalid total");
                    if (patch.has("currency")
                            && (!patch.get("currency").isTextual()
                                    || !patch.get("currency").asText().matches("[A-Z]{3}")))
                        throw bad("Invalid currency");
                    if (patch.has("invoice_date")) {
                        if (!patch.get("invoice_date").isTextual()) throw bad("Invalid date");
                        validDate(patch.get("invoice_date").asText());
                    }
                    BigDecimal total =
                            patch.has("total") ? patch.get("total").decimalValue() : old.total();
                    String currency =
                            patch.has("currency") ? patch.get("currency").asText() : old.currency();
                    String date =
                            patch.has("invoice_date")
                                    ? patch.get("invoice_date").asText()
                                    : old.invoiceDate();
                    return new Invoice(
                            id,
                            old.contactId(),
                            date,
                            old.positions(),
                            total,
                            currency,
                            old.email());
                });
    }

    public void delete(long id) {
        if (data.remove(id) == null) throw missing();
    }
}
