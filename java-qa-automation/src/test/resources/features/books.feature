@api @books
Feature: Book management

  Scenario Outline: Add a new book with price <price>
    Given a valid book with price "<price>"
    When the book is added to the bookstore
    Then the book can be retrieved by its ID

    @smoke
    Examples: Representative price
      | price |
      | 35.50 |

    Examples: Additional prices
      | price  |
      | 0.01   |
      | 10.00  |
      | 19.99  |
      | 49.99  |
      | 100.00 |
      | 250.50 |
      | 999.99 |
