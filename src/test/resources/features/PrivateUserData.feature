Feature: Private user data
  In order to protect personal information
  As an Erasmus student
  I want my email and account roles to be visible only to me and to admins

  Scenario: A student sees only the public fields of another student
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And I login as "amina" with password "password"
    When I view the profile of "luca"
    Then The response code is 200
    And the profile has username "luca"
    And the profile does not contain the field "email"
    And the profile does not contain the field "admin"
    And the profile does not contain the field "suspended"
    And the profile does not contain the field "authorities"

  Scenario: A student sees all their own fields
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I login as "amina" with password "password"
    When I view the profile of "amina"
    Then The response code is 200
    And the profile has email "amina@sample.app"
    And the profile has the field "admin"
    And the profile has the field "suspended"
    And the profile has the field "authorities"

  Scenario: An admin sees all the fields of a student
    Given an admin user exists with username "root" and password "password"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And I login as "root" with password "password"
    When I view the profile of "luca"
    Then The response code is 200
    And the profile has email "luca@sample.app"
    And the profile has the field "admin"
    And the profile has the field "suspended"
    And the profile has the field "authorities"

  Scenario: A student does not see the email of other students in the user list
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And There is a registered user with username "luca" and password "password" and email "luca@sample.app"
    And I login as "amina" with password "password"
    When I list the users
    Then The response code is 200
    And the user "luca" is in the list without an email

  Scenario: An anonymous visitor cannot list the users
    Given There is a registered user with username "amina" and password "password" and email "amina@sample.app"
    And I'm not logged in
    When I list the users
    Then The response code is 401
