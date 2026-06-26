@api
Feature: Posts API - CRUD operations via Rest Assured
  As a QA engineer
  I want to verify all CRUD endpoints on /posts
  So that I can confirm the API behaves as documented

  Background:
    Given the Posts API base URI is configured

  # ── GET ──────────────────────────────────────────────────────────────────────

  @smoke
  Scenario: GET all posts returns 200 with full list and correct headers
    When I send a GET request to "/posts"
    Then the response status code should be 200
    And the response should contain exactly 100 items
    And the response Content-Type should contain "application/json"
    And the response time should be under 3000 milliseconds

  @smoke
  Scenario: GET single post returns correct fields and 404 for unknown id
    When I send a GET request to "/posts/1"
    Then the response status code should be 200
    And the integer field "id" should equal 1
    And the integer field "userId" should equal 1
    And the string field "title" should not be empty
    When I send a GET request to "/posts/99999"
    Then the response status code should be 404

  # ── POST — data-driven via Scenario Outline + Examples ───────────────────────

  @regression
  Scenario Outline: POST creates a new post for each row in the examples table
    When I create a post with userId <userId>, title "<title>", and body "<body>"
    Then the response status code should be 201
    And the integer field "userId" should equal <userId>
    And the string field "title" should equal "<title>"
    And the string field "body" should equal "<body>"
    And the response body should contain a non-null "id"

    Examples: Test payloads
      | userId | title                      | body                              |
      | 1      | Automated Test Title One   | Automated test body content one   |
      | 2      | Automated Test Title Two   | Automated test body content two   |
      | 3      | Automated Test Title Three | Automated test body content three |

  # ── PUT ──────────────────────────────────────────────────────────────────────

  @regression
  Scenario: PUT fully replaces a post and returns updated fields
    When I send a PUT request to "/posts/1" with title "Updated Title via PUT" and body "Updated body via PUT"
    Then the response status code should be 200
    And the string field "title" should equal "Updated Title via PUT"
    And the string field "body" should equal "Updated body via PUT"
    And the integer field "id" should equal 1

  # ── DELETE ───────────────────────────────────────────────────────────────────

  @regression
  Scenario: DELETE a post returns 200
    When I send a DELETE request to "/posts/1"
    Then the response status code should be 200
