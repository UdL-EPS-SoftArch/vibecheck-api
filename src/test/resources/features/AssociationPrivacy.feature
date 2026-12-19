Feature: Protect creator and author associations
  In order to keep student data private and ownership trustworthy
  As the platform
  I want creator and author links to require authentication and to be immutable

  Background:
    Given a category named "Social" exists
    And a subcategory named "Meetups" belongs to category "Social"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And a comment with content "Original comment" exists on the event titled "Welcome picnic" and is authored by "luca"

  Scenario: An anonymous visitor cannot see the creator of an event
    Given I'm not logged in
    When I get the creator of the event titled "Welcome picnic"
    Then The response code is 401

  Scenario: An authenticated student can see the creator of an event
    Given I login as "luca" with password "password"
    When I get the creator of the event titled "Welcome picnic"
    Then The response code is 200

  Scenario: An anonymous visitor cannot see the author of a comment
    Given I'm not logged in
    When I get the author of the comment with content "Original comment"
    Then The response code is 401

  Scenario: An authenticated student can see the author of a comment
    Given I login as "luca" with password "password"
    When I get the author of the comment with content "Original comment"
    Then The response code is 200

  Scenario: The owner cannot reassign the creator of an event
    Given I login as "amina" with password "password"
    When I change the creator of the event titled "Welcome picnic" to "luca"
    Then The response code is 403
    And the event titled "Welcome picnic" is owned by "amina"

  Scenario: An anonymous visitor cannot reassign the creator of an event
    Given I'm not logged in
    When I change the creator of the event titled "Welcome picnic" to "luca"
    Then The response code is 401

  Scenario: The author cannot reassign the author of a comment through the link
    Given I login as "luca" with password "password"
    When I change the author of the comment with content "Original comment" to "amina"
    Then The response code is 403
    And the comment author stays "luca"

  Scenario: The author cannot hand over a comment by editing its author field
    Given I login as "luca" with password "password"
    When I edit the author of the comment with content "Original comment" to "amina"
    Then The response code is 403
    And the comment author stays "luca"

  Scenario: A student cannot change the subcategory of another student's event
    Given There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And I login as "luca" with password "password"
    When I change the subcategory of the event titled "Welcome picnic" to "Meetups"
    Then The response code is 403

  Scenario: The owner can change the subcategory of their event
    Given I login as "amina" with password "password"
    When I change the subcategory of the event titled "Welcome picnic" to "Meetups"
    Then The response code is 204

  Scenario: The author cannot move a comment to another event through the link
    Given I login as "luca" with password "password"
    When I change the event of the comment with content "Original comment" to the event titled "Welcome picnic"
    Then The response code is 403

  Scenario: A student can search the events they attend
    Given "luca" is registered for the event titled "Welcome picnic"
    And I login as "luca" with password "password"
    When I search the events attended by "luca"
    Then The response code is 200
    And the public events include "Welcome picnic"

  Scenario: A student cannot search the events another student attends
    Given "luca" is registered for the event titled "Welcome picnic"
    And I login as "amina" with password "password"
    When I search the events attended by "luca"
    Then The response code is 200
    And the public events list is empty

  Scenario: An anonymous visitor cannot search the events a student attends
    Given "luca" is registered for the event titled "Welcome picnic"
    And I'm not logged in
    When I search the events attended by "luca"
    Then The response code is 200
    And the public events list is empty
