package com.qa.factories;

import com.qa.tests.books.BookPriceTest;
import java.math.BigDecimal;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class BookTestFactory {

    @DataProvider(name = "prices")
    public Object[][] prices() {
        return new Object[][] {{"0.01"}, {"35.50"}, {"999.99"}};
    }

    @Factory(dataProvider = "prices")
    public Object[] create(String price) {
        return new Object[] {new BookPriceTest(new BigDecimal(price))};
    }
}
