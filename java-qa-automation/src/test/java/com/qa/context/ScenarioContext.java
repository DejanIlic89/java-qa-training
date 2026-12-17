package com.qa.context;

import com.qa.models.request.BookRequest;
import com.qa.models.response.BookResponse;
import com.qa.support.FrameworkComponents;

public class ScenarioContext {

    public final FrameworkComponents app = new FrameworkComponents();

    public BookRequest request;
    public BookResponse created;

}
