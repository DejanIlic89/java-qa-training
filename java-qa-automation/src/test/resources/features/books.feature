@books
Feature: Book management

  Scenario: Add a new book to the bookstore
    Given a valid book
    When the book is added to the bookstore
    Then the book can be retrieved by its ID
