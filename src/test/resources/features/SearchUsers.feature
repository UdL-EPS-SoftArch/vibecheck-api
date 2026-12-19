Feature: Search users
  In order to find the account I need to moderate
  As an admin
  I want to search users by username and status, one page at a time

  Background:
    Given an admin user exists
    And There is a registered user with username "mariarossi" and password "password" and email "rossi@sample.app"
    And There is a registered user with username "MariaBianchi" and password "password" and email "bianchi@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And the admin has suspended user "mariarossi"

  Scenario: An admin searches by part of the username, ignoring case
    Given I login as an admin
    When I search users by "maria"
    Then The response code is 200
    And the users found are "MariaBianchi,mariarossi"

  Scenario: An admin filters the search by status
    Given I login as an admin
    When I search users by "maria" that are suspended
    Then the users found are "mariarossi"
    When I search users by "maria" that are active
    Then the users found are "MariaBianchi"

  Scenario: The search is paged
    Given I login as an admin
    When I search users by "maria" in pages of 1
    Then the users found are "MariaBianchi"
    And the search has 2 pages

  Scenario: Wildcard characters are searched literally
    Given I login as an admin
    When I search users by "%"
    Then the users found are ""

  Scenario: A student cannot search users
    Given I login as "luca" with password "password"
    When I search users by "maria"
    Then The response code is 403

  Scenario: An unauthenticated visitor cannot search users
    Given I'm not logged in
    When I search users by "maria"
    Then The response code is 401
