@web
Feature: JSONPlaceholder website navigation and content verification
  I want to verify that the JSONPlaceholder website renders and navigates correctly
  So that API consumers have a reliable reference point

  # Background runs before every Scenario and Scenario Outline in this feature
  Background:
    Given I am on the JSONPlaceholder home page

  # ── Scenario: single concrete test case ──────────────────────────────────────

  @smoke
  Scenario: Home page loads with correct title, banner and code sample
    Then the page title should contain "JSONPlaceholder"
    And the announcement banner should be visible
    And a code sample block should be visible on the page

  # ── Scenario Outline + Examples: same steps run once per row ─────────────────

  @smoke @regression
  Scenario Outline: Navigation bar contains expected link "<linkText>"
    Then the navigation bar should contain the link "<linkText>"

    Examples: Primary nav links
      | linkText             |
      | Guide                |
      | Blog                 |
      | My JSON Server       |

  # ── Scenario: multi-step navigation flow ─────────────────────────────────────

  @regression
  Scenario: Guide page documents all major HTTP methods with code examples
    When I click the "Guide" link in the navigation bar
    Then I should be navigated to the guide page
    And the guide page should mention the HTTP method "POST"
    And the guide page should mention the HTTP method "DELETE"
    And the guide page should display at least 3 code blocks
