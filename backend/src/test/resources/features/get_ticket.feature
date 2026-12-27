Feature: Look up a ticket

  Scenario: A ticket that does not exist cannot be found
    When ticket 999999999 is requested
    Then the request is rejected with status 404
    And the explanation is "Ticket 999999999 not found"
