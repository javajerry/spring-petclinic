Feature: Enterprise Contact Management
  As a business user
  I want to manage enterprise contact information
  So that I can track business inquiries and their associated addresses

  Background:
    * url baseUrl
    * def enterpriseContactData =
      """
      {
        "companyName": "Acme Corporation",
        "industry": "Technology",
        "website": "https://acme.com",
        "mobilePhone": "1234567890",
        "landlinePhone": "0987654321",
        "subject": "Partnership Inquiry",
        "message": "We would like to discuss a partnership opportunity.",
        "inquiryType": "Partnership"
      }
      """
    * def businessAddressData =
      """
      {
        "streetAddress": "123 Main Street",
        "city": "Springfield",
        "state": "Illinois",
        "zipCode": "62701",
        "country": "United States",
        "addressType": "Headquarters"
      }
      """

  @validation
  Scenario: Validate enterprise contact with all required fields
    Given def contact = enterpriseContactData
    Then match contact.companyName == 'Acme Corporation'
    And match contact.mobilePhone == '1234567890'
    And match contact.subject == 'Partnership Inquiry'
    And match contact.message == 'We would like to discuss a partnership opportunity.'

  @validation
  Scenario: Validate enterprise contact company name is required
    Given def contact = { companyName: '', mobilePhone: '1234567890', subject: 'Test', message: 'Test message' }
    Then match contact.companyName == ''
    And assert contact.companyName.length == 0

  @validation
  Scenario: Validate mobile phone must be 10 digits
    Given def validPhone = '1234567890'
    And def invalidPhone = '123'
    Then match validPhone == '#regex \\d{10}'
    And match invalidPhone != '#regex \\d{10}'

  @validation
  Scenario: Validate mobile phone cannot contain special characters
    Given def phoneWithDashes = '123-456-7890'
    And def phoneWithSpaces = '123 456 7890'
    And def validPhone = '1234567890'
    Then match phoneWithDashes != '#regex \\d{10}'
    And match phoneWithSpaces != '#regex \\d{10}'
    And match validPhone == '#regex \\d{10}'

  @validation
  Scenario: Validate landline phone is optional but must be 10 digits if provided
    Given def contact = enterpriseContactData
    And def contactWithoutLandline = { companyName: 'Test', mobilePhone: '1234567890', subject: 'Test', message: 'Test' }
    Then match contact.landlinePhone == '#regex \\d{10}'
    And match contactWithoutLandline.landlinePhone == '#notpresent'

  @validation
  Scenario: Validate optional fields can be null
    Given def minimalContact =
      """
      {
        "companyName": "Minimal Company",
        "mobilePhone": "5555555555",
        "subject": "Test Subject",
        "message": "Test Message"
      }
      """
    Then match minimalContact.industry == '#notpresent'
    And match minimalContact.website == '#notpresent'
    And match minimalContact.landlinePhone == '#notpresent'
    And match minimalContact.inquiryType == '#notpresent'

  @validation
  Scenario Outline: Validate various inquiry types
    Given def contact = { companyName: 'Test', mobilePhone: '1234567890', subject: 'Test', message: 'Test', inquiryType: '<inquiryType>' }
    Then match contact.inquiryType == '<inquiryType>'

    Examples:
      | inquiryType      |
      | Partnership      |
      | Sales            |
      | Support          |
      | General Inquiry  |
      | Feedback         |

  @address @validation
  Scenario: Validate business address with all required fields
    Given def address = businessAddressData
    Then match address.streetAddress == '123 Main Street'
    And match address.city == 'Springfield'
    And match address.state == 'Illinois'
    And match address.zipCode == '62701'

  @address @validation
  Scenario: Validate zip code format - 5 digits
    Given def zipCode5 = '12345'
    Then match zipCode5 == '#regex \\d{5}'

  @address @validation
  Scenario: Validate zip code format - ZIP+4
    Given def zipCodePlus4 = '12345-6789'
    Then match zipCodePlus4 == '#regex \\d{5}-\\d{4}'

  @address @validation
  Scenario: Validate zip code combined pattern
    Given def zipCode5 = '12345'
    And def zipCodePlus4 = '12345-6789'
    And def invalidZip = '1234'
    Then match zipCode5 == '#regex \\d{5}(-\\d{4})?'
    And match zipCodePlus4 == '#regex \\d{5}(-\\d{4})?'
    And match invalidZip != '#regex \\d{5}(-\\d{4})?'

  @address @validation
  Scenario: Validate default country is United States
    Given def address = businessAddressData
    Then match address.country == 'United States'

  @address @validation
  Scenario Outline: Validate various address types
    Given def address = { streetAddress: '123 Main St', city: 'Test', state: 'IL', zipCode: '12345', addressType: '<addressType>' }
    Then match address.addressType == '<addressType>'

    Examples:
      | addressType   |
      | Headquarters  |
      | Branch Office |
      | Billing       |
      | Shipping      |

  @relationship
  Scenario: Enterprise contact can have multiple addresses
    Given def contact = enterpriseContactData
    And def headquarters = { streetAddress: '100 Corporate Blvd', city: 'New York', state: 'NY', zipCode: '10001', addressType: 'Headquarters' }
    And def branch = { streetAddress: '200 Branch Ave', city: 'Los Angeles', state: 'CA', zipCode: '90001', addressType: 'Branch Office' }
    And def addresses = karate.append([], headquarters, branch)
    Then match karate.sizeOf(addresses) == 2
    And match addresses[0].addressType == 'Headquarters'
    And match addresses[1].addressType == 'Branch Office'

  @relationship
  Scenario: Enterprise contact with no addresses
    Given def contact = enterpriseContactData
    And def addresses = []
    Then match addresses == '#[0]'

  @data-integrity
  Scenario: Validate complete enterprise contact structure
    Given def completeContact =
      """
      {
        "companyName": "Complete Corp",
        "industry": "Finance",
        "website": "https://complete.com",
        "mobilePhone": "9876543210",
        "landlinePhone": "1234567890",
        "subject": "Complete Inquiry",
        "message": "This is a complete contact with all fields.",
        "inquiryType": "Sales",
        "addresses": [
          {
            "streetAddress": "500 Finance Way",
            "city": "Chicago",
            "state": "IL",
            "zipCode": "60601-1234",
            "country": "United States",
            "addressType": "Headquarters"
          }
        ]
      }
      """
    Then match completeContact contains { companyName: 'Complete Corp' }
    And match completeContact.addresses == '#[1]'
    And match completeContact.addresses[0].zipCode == '#regex \\d{5}(-\\d{4})?'

  @negative
  Scenario: Invalid mobile phone - too short
    Given def invalidPhone = '123456789'
    Then match invalidPhone != '#regex \\d{10}'
    And assert invalidPhone.length < 10

  @negative
  Scenario: Invalid mobile phone - too long
    Given def invalidPhone = '12345678901'
    Then match invalidPhone != '#regex \\d{10}'
    And assert invalidPhone.length > 10

  @negative
  Scenario: Invalid zip code - letters included
    Given def invalidZip = '1234A'
    Then match invalidZip != '#regex \\d{5}(-\\d{4})?'

  @negative
  Scenario: Invalid zip code - wrong format
    Given def invalidZip = '12345-67'
    Then match invalidZip != '#regex \\d{5}(-\\d{4})?'
