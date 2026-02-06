Feature: State Formatter for Enterprise Contact Us Page
  As a user of the Enterprise Contact Us form
  I want to be able to select a valid US state
  So that my business address is properly formatted

  Background:
    * def StateFormatter = Java.type('org.springframework.samples.petclinic.contact.StateFormatter')
    * def formatter = new StateFormatter()
    * def Locale = Java.type('java.util.Locale')
    * def locale = Locale.ENGLISH

  Scenario: Print a valid state code
    Given def state = 'NY'
    When def result = formatter.print(state, locale)
    Then match result == 'NY'

  Scenario: Print null state returns empty string
    Given def state = null
    When def result = formatter.print(state, locale)
    Then match result == ''

  Scenario: Parse valid uppercase state code
    Given def input = 'CA'
    When def result = formatter.parse(input, locale)
    Then match result == 'CA'

  Scenario: Parse valid lowercase state code converts to uppercase
    Given def input = 'tx'
    When def result = formatter.parse(input, locale)
    Then match result == 'TX'

  Scenario: Parse valid mixed case state code converts to uppercase
    Given def input = 'Fl'
    When def result = formatter.parse(input, locale)
    Then match result == 'FL'

  Scenario: Parse state code with whitespace trims and converts
    Given def input = '  wa  '
    When def result = formatter.parse(input, locale)
    Then match result == 'WA'

  Scenario: Parse DC (District of Columbia)
    Given def input = 'dc'
    When def result = formatter.parse(input, locale)
    Then match result == 'DC'

  Scenario Outline: Parse all valid US states
    Given def input = '<state>'
    When def result = formatter.parse(input, locale)
    Then match result == '<state>'

    Examples:
      | state |
      | AL    |
      | AK    |
      | AZ    |
      | AR    |
      | CA    |
      | CO    |
      | CT    |
      | DE    |
      | FL    |
      | GA    |
      | HI    |
      | ID    |
      | IL    |
      | IN    |
      | IA    |
      | KS    |
      | KY    |
      | LA    |
      | ME    |
      | MD    |
      | MA    |
      | MI    |
      | MN    |
      | MS    |
      | MO    |
      | MT    |
      | NE    |
      | NV    |
      | NH    |
      | NJ    |
      | NM    |
      | NY    |
      | NC    |
      | ND    |
      | OH    |
      | OK    |
      | OR    |
      | PA    |
      | RI    |
      | SC    |
      | SD    |
      | TN    |
      | TX    |
      | UT    |
      | VT    |
      | VA    |
      | WA    |
      | WV    |
      | WI    |
      | WY    |
      | DC    |

  Scenario: Invalid state code throws ParseException
    Given def input = 'XX'
    * def caught = false
    * def result = null
    * eval try { result = formatter.parse(input, locale) } catch(e) { caught = true }
    Then match caught == true

  Scenario: Empty string throws ParseException
    Given def input = ''
    * def caught = false
    * def result = null
    * eval try { result = formatter.parse(input, locale) } catch(e) { caught = true }
    Then match caught == true

  Scenario: Whitespace only throws ParseException
    Given def input = '   '
    * def caught = false
    * def result = null
    * eval try { result = formatter.parse(input, locale) } catch(e) { caught = true }
    Then match caught == true

  Scenario: Verify US states list contains 51 entries (50 states + DC)
    * def states = StateFormatter.getUsStates()
    Then match karate.sizeOf(states) == 51
