Feature: Delete user account
  In order to control my personal data
  As a registered Erasmus student
  I want to delete my own account without affecting other students

  Background:
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And a category named "Social" exists
    And a subcategory named "Meetups" belongs to category "Social"

  Scenario: A student deletes their own account
    Given I login as "amina" with password "password"
    When I delete the user "amina"
    Then The response code is 204
    And the user "amina" no longer exists
    And I cannot login with username "amina" and password "password"
    And the user "luca" still exists

  Scenario: A student cannot delete another student's account
    Given I login as "amina" with password "password"
    When I delete the user "luca"
    Then The response code is 403
    And the user "luca" still exists

  Scenario: An unauthenticated visitor cannot delete an account
    Given I'm not logged in
    When I delete the user "amina"
    Then The response code is 401
    And the user "amina" still exists

  Scenario: An admin can delete a student's account
    Given an admin user exists
    And I login as an admin
    When I delete the user "amina"
    Then The response code is 204
    And the user "amina" no longer exists

  Scenario: Deleting an account that does not exist is reported
    Given an admin user exists
    And I login as an admin
    When I delete the user "ghost"
    Then The response code is 404

  Scenario: An account that still owns an event cannot be deleted
    Given an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I delete the user "amina"
    Then The response code is 409
    And the user "amina" still exists
    And the event titled "Welcome picnic" is owned by "amina"

  Scenario: An account that still has a comment cannot be deleted
    Given an event titled "Welcome picnic" exists and is owned by "luca"
    And a comment with content "See you there" exists on the event titled "Welcome picnic" and is authored by "amina"
    And I login as "amina" with password "password"
    When I delete the user "amina"
    Then The response code is 409
    And the user "amina" still exists
    And the comment with content "See you there" still exists
