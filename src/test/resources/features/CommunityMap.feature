Feature: Community map directory
  Background:
    Given There is a registered user with username "amira" and password "password" and email "amira@sample.app"
    And There is a registered user with username "leo" and password "password" and email "leo@sample.app"
    And I login as "amira" with password "password"
    When I update my profile with the JSON body:
      """
      {"originCountry":"BA","homeCity":"Sarajevo","showOnCommunityMap":true}
      """
    Then The response code is 200

  Scenario: Only signed-in students can browse the directory
    Given I'm not logged in
    When I request the community map directory
    Then The response code is 401

  Scenario: The directory only contains shared profiles, without private fields
    Given I login as "leo" with password "password"
    When I request the community map directory
    Then The response code is 200
    And the only map member is "amira" from "Sarajevo" in "BA"

  Scenario: The directory also hides the caller's private fields
    When I request the community map directory
    Then The response code is 200
    And the only map member is "amira" from "Sarajevo" in "BA"

  Scenario: Withdrawing consent removes the student from the next response
    When I update my profile with the JSON body:
      """
      {"showOnCommunityMap":false}
      """
    Then The response code is 200
    Given I login as "leo" with password "password"
    When I request the community map directory
    Then The response code is 200
    And the community map directory is empty

  Scenario: Suspended accounts disappear even if sharing was enabled
    Given an admin user exists
    And I login as an admin
    When I suspend the user "amira"
    Then The response code is 200
    Given I login as "leo" with password "password"
    When I request the community map directory
    Then The response code is 200
    And the community map directory is empty
