package com.qa.support;

import com.qa.clients.BookClient;
import com.qa.clients.InvoiceClient;
import com.qa.config.ConfigLoader;
import com.qa.workflows.BookWorkflow;
import com.qa.specifications.RequestSpecFactory;

// Composition root: one place to wire dependencies, no shared mutable per-test state.
public final class FrameworkComponents {

    private final RequestSpecFactory specs = new RequestSpecFactory(ConfigLoader.load());

    private final BookClient books = new BookClient(specs);
    private final InvoiceClient invoices = new InvoiceClient(specs);
    private final BookWorkflow bookWorkflow = new BookWorkflow(books);

    public BookClient books() {
        return books;
    }

    public InvoiceClient invoices() {
        return invoices;
    }

    public BookWorkflow bookWorkflow() {
        return bookWorkflow;
    }
}
