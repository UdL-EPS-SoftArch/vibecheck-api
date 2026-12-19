Feature: Dismiss a report
  In order to keep content that was reported without a good reason
  As an admin
  I want to dismiss a report without removing the content

  Background:
    Given a category named "Social" exists
    And a subcategory named "Meetups" belongs to category "Social"
    And an admin user exists
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And a comment with content "Harmless comment" exists on the event titled "Welcome picnic" and is authored by "amina"

  Scenario: An admin dismisses the report on an event
    Given the event titled "Welcome picnic" has been reported by "luca"
    And I login as an admin
    When I dismiss the only report
    Then The response code is 204
    And there are 0 stored reports
    And the event titled "Welcome picnic" is owned by "amina"

  Scenario: An admin dismisses the report on a comment
    Given the comment with content "Harmless comment" has been reported by "luca"
    And I login as an admin
    When I dismiss the only report
    Then The response code is 204
    And there are 0 stored reports
    And the comment with content "Harmless comment" still exists

  Scenario: A student cannot dismiss a report
    Given the event titled "Welcome picnic" has been reported by "luca"
    And I login as "luca" with password "password"
    When I dismiss the only report
    Then The response code is 403
    And there are 1 stored reports

  Scenario: An unauthenticated visitor cannot dismiss a report
    Given the event titled "Welcome picnic" has been reported by "luca"
    And I'm not logged in
    When I dismiss the only report
    Then The response code is 401
    And there are 1 stored reports
