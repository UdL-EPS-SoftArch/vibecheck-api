Feature: Manage subcategories
  In order to keep event subcategories consistent
  As an administrator
  I want only admins to create, rename and delete subcategories

  Background:
    Given a category named "Social" exists

  Scenario: A standard user cannot create a subcategory
    Given There is a registered user with username "category-user" and password "password" and email "category-user@sample.app"
    And I login as "category-user" with password "password"
    When I create a subcategory named "User-created subcategory" in category "Social"
    Then The response code is 403
    And the subcategory named "User-created subcategory" has not been created

  Scenario: An unauthenticated visitor cannot create a subcategory
    Given I'm not logged in
    When I create a subcategory named "Visitor-created subcategory" in category "Social"
    Then The response code is 401
    And the subcategory named "Visitor-created subcategory" has not been created

  Scenario: An admin can create a subcategory
    Given an admin user exists
    And I login as an admin
    When I create a subcategory named "Admin-created subcategory" in category "Social"
    Then The response code is 201
    And the subcategory named "Admin-created subcategory" has been created

  Scenario: An admin cannot create a subcategory without a name
    Given an admin user exists
    And I login as an admin
    When I create a subcategory named "" in category "Social"
    Then The response code is 400

  Scenario: An admin cannot create a subcategory without a category
    Given an admin user exists
    And I login as an admin
    When I create a subcategory named "Orphan subcategory" without a category
    Then The response code is 400
    And the subcategory named "Orphan subcategory" has not been created

  Scenario: A standard user cannot delete a subcategory
    Given a subcategory named "Protected subcategory" belongs to category "Social"
    And There is a registered user with username "category-user" and password "password" and email "category-user@sample.app"
    And I login as "category-user" with password "password"
    When I delete the subcategory named "Protected subcategory"
    Then The response code is 403
    And the subcategory named "Protected subcategory" still exists

  Scenario: An admin can delete a subcategory
    Given a subcategory named "Admin-deleted subcategory" belongs to category "Social"
    And an admin user exists
    And I login as an admin
    When I delete the subcategory named "Admin-deleted subcategory"
    Then The response code is 204
    And the subcategory named "Admin-deleted subcategory" no longer exists

  Scenario: An unauthenticated visitor can view a subcategory
    Given a subcategory named "Public subcategory" belongs to category "Social"
    And I'm not logged in
    When I view the subcategory named "Public subcategory"
    Then The response code is 200

  Scenario: An admin can rename a subcategory
    Given a subcategory named "Old subcategory" belongs to category "Social"
    And an admin user exists
    And I login as an admin
    When I rename the subcategory named "Old subcategory" to "New subcategory"
    Then The response code is 200
    And the subcategory named "New subcategory" has been created
    And the subcategory named "Old subcategory" no longer exists

  Scenario: An admin cannot rename a subcategory to a blank name
    Given a subcategory named "Named subcategory" belongs to category "Social"
    And an admin user exists
    And I login as an admin
    When I rename the subcategory named "Named subcategory" to ""
    Then The response code is 400
    And the subcategory named "Named subcategory" still exists

  Scenario: A standard user cannot rename a subcategory
    Given a subcategory named "Protected subcategory" belongs to category "Social"
    And There is a registered user with username "category-user" and password "password" and email "category-user@sample.app"
    And I login as "category-user" with password "password"
    When I rename the subcategory named "Protected subcategory" to "Hijacked subcategory"
    Then The response code is 403
    And the subcategory named "Protected subcategory" still exists

  Scenario: An unauthenticated visitor cannot delete a subcategory
    Given a subcategory named "Protected subcategory" belongs to category "Social"
    And I'm not logged in
    When I delete the subcategory named "Protected subcategory"
    Then The response code is 401
    And the subcategory named "Protected subcategory" still exists

  Scenario: A subcategory used by an event cannot be deleted
    Given a subcategory named "Used subcategory" belongs to category "Social"
    And an event titled "Welcome picnic" exists in subcategory "Used subcategory"
    And an admin user exists
    And I login as an admin
    When I delete the subcategory named "Used subcategory"
    Then The response code is 409
    And the subcategory named "Used subcategory" still exists
