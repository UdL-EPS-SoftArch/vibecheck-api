Feature: Create event
  In order to organize activities for other Erasmus students
  As a registered student
  I want to create an event

  Background:
    Given a category named "Social" exists
    And a subcategory named "Meetups" belongs to category "Social"

  Scenario: A logged-in student creates an event
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I create an event with:
      | title           | Welcome picnic                    |
      | description     | Meet other Erasmus students       |
      | address         | City park                         |
      | dateTime        | 2030-11-10T16:00:00Z              |
      | maxParticipants | 20                                |
      | estimatedCost   | 5.00                              |
      | subcategory     | Meetups                           |
    Then The response code is 201
    And the created event has title "Welcome picnic"
    And the created event is owned by "amina"

  Scenario Outline: The event date must be a UTC instant or carry an offset
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I create an event with:
      | title           | Welcome picnic              |
      | description     | Meet other Erasmus students |
      | address         | City park                   |
      | dateTime        | <dateTime>                  |
      | maxParticipants | 20                          |
      | estimatedCost   | 5.00                        |
      | subcategory     | Meetups                     |
    Then The response code is <status>

    Examples:
      | dateTime                  | status |
      | 2030-11-10T16:00:00+01:00 | 201    |
      | 2030-11-10T16:00:00       | 400    |

  Scenario: An unauthenticated visitor cannot create an event
    Given I'm not logged in
    When I create an event with:
      | title           | Welcome picnic                    |
      | description     | Meet other Erasmus students       |
      | address         | City park                         |
      | dateTime        | 2030-11-10T16:00:00Z              |
      | maxParticipants | 20                                |
      | estimatedCost   | 5.00                              |
      | subcategory     | Meetups                           |
    Then The response code is 401

  Scenario Outline: An event cannot be created without a required field
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I create an event without "<field>"
    Then The response code is 400

    Examples:
      | field           |
      | title           |
      | description     |
      | address         |
      | dateTime        |
      | maxParticipants |
      | estimatedCost   |
      | subcategory     |

  Scenario Outline: A new event cannot be dated in the past
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I create an event with:
      | title           | Welcome picnic              |
      | description     | Meet other Erasmus students |
      | address         | City park                   |
      | dateTime        | <dateTime>                  |
      | maxParticipants | 20                          |
      | estimatedCost   | 5.00                        |
      | subcategory     | Meetups                     |
    Then The response code is 400

    Examples:
      | dateTime            |
      | 2000-01-01T10:00:00Z |
      | 2020-06-15T16:00:00Z |

  Scenario Outline: An event cannot be created with an invalid value
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I create an event with:
      | title           | Welcome picnic              |
      | description     | Meet other Erasmus students |
      | address         | City park                   |
      | dateTime        | 2030-11-10T16:00:00Z        |
      | maxParticipants | <maxParticipants>           |
      | estimatedCost   | <estimatedCost>             |
      | subcategory     | Meetups                     |
    Then The response code is 400

    Examples:
      | maxParticipants | estimatedCost |
      | 0               | 5.00          |
      | -3              | 5.00          |
      | 20              | -1.00         |
