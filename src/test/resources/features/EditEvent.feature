Feature: Edit event
  In order to keep event information up to date
  As an event owner or admin
  I want to edit events

  Background:
    Given a category named "Social" exists
    And a subcategory named "Meetups" belongs to category "Social"

  Scenario: The owner updates their event
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Welcome picnic" with:
      | title           | Erasmus welcome picnic              |
      | description     | Meet other Erasmus students         |
      | address         | Riverside park                      |
      | dateTime        | 2030-11-11T16:00:00Z                 |
      | maxParticipants | 25                                  |
      | estimatedCost   | 6.00                                |
      | subcategory     | Meetups                             |
    Then The response code is 200
    And the event titled "Erasmus welcome picnic" is owned by "amina"

  Scenario: The owner cannot move an upcoming event to a past date
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Welcome picnic" with:
      | dateTime | 2020-06-15T16:00:00Z |
    Then The response code is 400

  Scenario: The owner can still edit an event that already took place without changing its date
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And a past event titled "Old picnic" that took place on "2020-06-15T16:00:00Z" is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Old picnic" with:
      | description | Photos of the day |
    Then The response code is 200

  Scenario: The owner cannot move an event that already took place to another past date
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And a past event titled "Old picnic" that took place on "2020-06-15T16:00:00Z" is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Old picnic" with:
      | dateTime | 2021-01-01T10:00:00Z |
    Then The response code is 400

  Scenario: The owner can reschedule an event that already took place to a future date
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And a past event titled "Old picnic" that took place on "2020-06-15T16:00:00Z" is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Old picnic" with:
      | dateTime | 2030-11-11T16:00:00Z |
    Then The response code is 200

  Scenario Outline: The owner cannot update an event without a required field
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Welcome picnic" without "<field>"
    Then The response code is 400

    Examples:
      | field           |
      | title           |
      | description     |
      | address         |
      | dateTime        |
      | maxParticipants |
      | estimatedCost   |

  Scenario: The owner replaces an event without a subcategory and keeps the stored one
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Welcome picnic" without "subcategory"
    Then The response code is 200
    And the event titled "Welcome picnic" is in subcategory "Meetups"

  Scenario: The owner replaces an event without a creator and keeps the stored one
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I replace the event titled "Welcome picnic" without a creator
    Then The response code is 200
    And the event titled "Welcome picnic" is owned by "amina"

  Scenario: Naming another creator in a replacement does not give the event away
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I replace the event titled "Welcome picnic" naming "luca" as creator
    Then The response code is 200
    And the event titled "Welcome picnic" is owned by "amina"

  Scenario: A student cannot replace another student's event without a creator
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "luca" with password "password"
    When I replace the event titled "Welcome picnic" without a creator
    Then The response code is 404

  Scenario: The owner updates an event without changing its subcategory
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "amina" with password "password"
    When I update the event titled "Welcome picnic" with:
      | title | Picnic without subcategory |
    Then The response code is 200
    And the event titled "Picnic without subcategory" is owned by "amina"

  Scenario: An unauthenticated visitor cannot update an event
    Given I'm not logged in
    And an event titled "Welcome picnic" exists and is owned by "amina"
    When I update the event titled "Welcome picnic" with:
      | title | Updated picnic |
    Then The response code is 401

  Scenario: A student cannot update another student's event
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as "luca" with password "password"
    When I update the event titled "Welcome picnic" with:
      | title | Updated picnic |
    Then The response code is 404

  Scenario: The owner cannot update an event that does not exist
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I update the event titled "Missing event" with:
      | title | Updated event |
    Then The response code is 404

  Scenario: An admin can update another student's event
    Given an admin user exists
    And an event titled "Welcome picnic" exists and is owned by "amina"
    And I login as an admin
    When I update the event titled "Welcome picnic" with:
      | title | Moderated picnic |
    Then The response code is 200
