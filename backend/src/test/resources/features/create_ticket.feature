Feature: Create a ticket
  Anyone can report a problem by creating a ticket.
  A title has at most 200 characters and a description at most 2000.

  Scenario: A new ticket is open and can be found at its location
    When a ticket is submitted with title "打印机坏了", description "三楼卡纸" and priority "HIGH"
    Then the ticket is created
    And the ticket contains the submitted values
    And the ticket has status "OPEN"
    And the ticket was created just now
    And the ticket is stored with the same values
    And its location leads to the same ticket

  Scenario: The priority is medium unless stated otherwise
    When a ticket is submitted without a priority
    Then the ticket is created
    And the ticket has priority "MEDIUM"
    And the ticket is stored with the same values

  Scenario Outline: A ticket can have <priority> priority
    When a ticket is submitted with priority "<priority>"
    Then the ticket is created
    And the ticket has priority "<priority>"
    And its location leads to the same ticket

    Examples:
      | priority |
      | LOW      |
      | MEDIUM   |
      | HIGH     |

  Scenario Outline: The longest allowed text in <script> is kept unchanged
    When a ticket is submitted with a title of 200 and a description of 2000 "<character>" characters
    Then the ticket is created
    And the ticket contains the submitted values
    And the ticket is stored with the same values
    And its location leads to the same ticket

    Examples:
      | script  | character |
      | English | a         |
      | Chinese | 中         |
      | emoji   | 😀        |

  Scenario: Tickets with the same content are separate tickets
    When a ticket is submitted with title "Printer broken", description "Paper jam" and priority "LOW"
    Then the ticket is created
    And submitting it again creates a different ticket

  Scenario Outline: A ticket is rejected when its <field> is <problem>
    When a ticket is submitted with a <field> that is <problem>
    Then the request is rejected with status 400
    And the explanation is about the <field>

    Examples:
      | field       | problem  |
      | title       | missing  |
      | title       | empty    |
      | title       | blank    |
      | title       | too long |
      | description | missing  |
      | description | empty    |
      | description | blank    |
      | description | too long |

  Scenario: A ticket with an unknown priority is rejected
    When a ticket is submitted with priority "URGENT"
    Then the request is rejected with status 400
