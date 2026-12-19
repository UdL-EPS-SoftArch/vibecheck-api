@community-origin
Feature: Share a student's home city with the community by choice
  Background:
    Given There is a registered user with username "amira" and password "password" and email "amira@sample.app"
    And There is a registered user with username "leo" and password "password" and email "leo@sample.app"
    And I login as "amira" with password "password"

  Scenario: A new student registers with a private origin
    Given I'm not logged in
    When I register a student with a home city:
      """
      {"username":"alma","fullName":"Alma","email":"alma@sample.app","password":"password","homeCity":"Mostar","originCountry":"BA"}
      """
    Then The response code is 201
    Given I login as "alma" with password "password"
    When I view the profile of "alma"
    Then the profile shows home city "Mostar" in country "BA"
    Given I login as "leo" with password "password"
    When I view the profile of "alma"
    Then The response code is 200
    And the profile does not contain the field "homeCity"

  Scenario: A student can save an origin without publishing it
    When I update my profile with the JSON body:
      """
      {"originCountry":"BA","homeCity":"Sarajevo"}
      """
    Then The response code is 200
    When I view the profile of "amira"
    Then the profile shows home city "Sarajevo" in country "BA"
    Given I login as "leo" with password "password"
    When I view the profile of "amira"
    Then The response code is 200
    And the profile does not contain the field "homeCity"
    And the profile does not contain the field "originCountry"

  Scenario: Sharing can be withdrawn without losing the saved city
    When I update my profile with the JSON body:
      """
      {"originCountry":"ES","homeCity":"Lleida","showOnCommunityMap":true}
      """
    Then The response code is 200
    Given I login as "leo" with password "password"
    When I view the profile of "amira"
    Then the profile shows home city "Lleida" in country "ES"
    And the profile does not contain the field "email"
    Given I login as "amira" with password "password"
    When I update my profile with the JSON body:
      """
      {"showOnCommunityMap":false}
      """
    Then The response code is 200
    And the profile shows home city "Lleida" in country "ES"
    Given I login as "leo" with password "password"
    When I view the profile of "amira"
    Then The response code is 200
    And the profile does not contain the field "homeCity"
    And the profile does not contain the field "originCountry"

  Scenario Outline: Reject incomplete or invalid origins
    When I update my profile with the JSON body:
      """
      <payload>
      """
    Then The response code is 400
    Examples:
      | payload                                      |
      | {"showOnCommunityMap":true}                  |
      | {"originCountry":"BA"}                       |
      | {"homeCity":"Sarajevo"}                      |
      | {"originCountry":"ZZ","homeCity":"Sarajevo"} |
      | {"originCountry":"BA","homeCity":"   "}      |
