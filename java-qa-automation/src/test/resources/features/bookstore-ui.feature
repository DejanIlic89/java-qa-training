@ui
Feature: Bookstore user interface

  Scenario: View the bookstore catalog
    Given the bookstore page is open
    Then the books table is displayed

  @books
  Scenario: Book created through API is visible in the bookstore
    Given a valid book
    When the book is added to the bookstore
    And the bookstore page is open
    Then the added book is displayed in the books table

  @books
  Scenario: Add a new book through the user interface
    Given a valid book
    And the bookstore page is open
    When the user adds the book through the user interface
    Then the added book is displayed in the books table
    And the book can be retrieved by its ID
