Feature: Check the health of the service

  Scenario: The service and its database are working
    When the health of the service is requested
    Then the service is "UP" and its database is "UP"
