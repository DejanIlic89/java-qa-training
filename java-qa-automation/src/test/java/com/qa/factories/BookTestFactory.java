package com.qa.factories;

import com.qa.tests.books.BookPriceTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

import java.math.BigDecimal;

public class BookTestFactory {

    @DataProvider(name = "prices")
    public Object[][] prices() {
        return new Object[][] {
                {"0.01"}, {"35.50"}, {"999.99"}
        };
    }

    @Factory(dataProvider = "prices")
    public Object[] create(String price) {
        return new Object[] {
                new BookPriceTest(new BigDecimal(price))
        };
    }

}
