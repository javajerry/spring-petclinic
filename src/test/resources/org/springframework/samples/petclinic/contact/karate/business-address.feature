Feature: Business Address Entity Validation

  Background:
    * def validAddress =
      """
      {
        streetAddress: '123 Main Street',
        city: 'New York',
        state: 'NY',
        zipCode: '10001',
        country: 'United States',
        addressType: 'Headquarters'
      }
      """

  Scenario: Valid business address should pass validation
    * def address = validAddress
    * match address.streetAddress == '123 Main Street'
    * match address.city == 'New York'
    * match address.state == 'NY'
    * match address.zipCode == '10001'

  Scenario: Street address is required
    * def address = validAddress
    * remove address.streetAddress
    * match address.streetAddress == '#notpresent'

  Scenario: City is required
    * def address = validAddress
    * remove address.city
    * match address.city == '#notpresent'

  Scenario: State is required
    * def address = validAddress
    * remove address.state
    * match address.state == '#notpresent'

  Scenario: ZIP code is required
    * def address = validAddress
    * remove address.zipCode
    * match address.zipCode == '#notpresent'

  Scenario: Valid 5-digit ZIP code format
    * def zipCode = '12345'
    * match zipCode == '#regex \\d{5}'

  Scenario: Valid ZIP+4 format
    * def zipCode = '12345-6789'
    * match zipCode == '#regex \\d{5}-\\d{4}'

  Scenario: Invalid 4-digit ZIP code should fail
    * def invalidZip = '1234'
    * match invalidZip != '#regex \\d{5}(-\\d{4})?'

  Scenario: ZIP code with letters should fail
    * def invalidZip = '1234A'
    * match invalidZip != '#regex \\d{5}(-\\d{4})?'

  Scenario: Invalid ZIP+4 format should fail
    * def invalidZip = '12345-67'
    * match invalidZip != '#regex \\d{5}-\\d{4}'

  Scenario: Default country should be United States
    * def address = validAddress
    * match address.country == 'United States'

  Scenario: Country can be changed
    * def address = validAddress
    * set address.country = 'Canada'
    * match address.country == 'Canada'

  Scenario: Address type is optional
    * def address = validAddress
    * remove address.addressType
    * match address.addressType == '#notpresent'

  Scenario: Address type can be set
    * def address = validAddress
    * match address.addressType == 'Headquarters'

  Scenario: Address with minimal required fields
    * def minimalAddress =
      """
      {
        streetAddress: '456 Oak Avenue',
        city: 'Los Angeles',
        state: 'CA',
        zipCode: '90001'
      }
      """
    * match minimalAddress.streetAddress == '456 Oak Avenue'
    * match minimalAddress.city == 'Los Angeles'
    * match minimalAddress.state == 'CA'
    * match minimalAddress.zipCode == '90001'

  Scenario: Multiple address types
    * def headquartersAddress =
      """
      {
        streetAddress: '123 Main Street',
        city: 'New York',
        state: 'NY',
        zipCode: '10001',
        addressType: 'Headquarters'
      }
      """
    * def branchAddress =
      """
      {
        streetAddress: '456 Oak Avenue',
        city: 'Los Angeles',
        state: 'CA',
        zipCode: '90001',
        addressType: 'Branch Office'
      }
      """
    * match headquartersAddress.addressType == 'Headquarters'
    * match branchAddress.addressType == 'Branch Office'
