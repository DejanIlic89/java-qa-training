package com.qa.support;

import com.qa.api.clients.BookClient;
import com.qa.api.clients.InvoiceClient;
import com.qa.api.specifications.RequestSpecFactory;
import com.qa.api.workflows.BookWorkflow;
import com.qa.core.config.ConfigLoader;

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
