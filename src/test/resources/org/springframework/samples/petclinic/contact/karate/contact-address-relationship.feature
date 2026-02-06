Feature: Enterprise Contact and Business Address Relationship

  Background:
    * def validContact =
      """
      {
        companyName: 'Acme Corporation',
        industry: 'Technology',
        website: 'https://www.acme.com',
        mobilePhone: '1234567890',
        landlinePhone: '9876543210',
        subject: 'Business Inquiry',
        message: 'We would like to discuss partnership opportunities.',
        inquiryType: 'Partnership',
        addresses: []
      }
      """

    * def headquartersAddress =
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

    * def branchAddress =
      """
      {
        streetAddress: '456 Oak Avenue',
        city: 'Los Angeles',
        state: 'CA',
        zipCode: '90001',
        country: 'United States',
        addressType: 'Branch Office'
      }
      """

  Scenario: Contact can have no addresses
    * def contact = validContact
    * match contact.addresses == []
    * match contact.addresses == '#[0]'

  Scenario: Contact can have one address
    * def contact = validContact
    * set contact.addresses[0] = headquartersAddress
    * match contact.addresses == '#[1]'
    * match contact.addresses[0].streetAddress == '123 Main Street'

  Scenario: Contact can have multiple addresses
    * def contact = validContact
    * set contact.addresses[0] = headquartersAddress
    * set contact.addresses[1] = branchAddress
    * match contact.addresses == '#[2]'
    * match contact.addresses[0].addressType == 'Headquarters'
    * match contact.addresses[1].addressType == 'Branch Office'

  Scenario: Address belongs to contact
    * def contact = validContact
    * set contact.addresses[0] = headquartersAddress
    * match contact.addresses[0].city == 'New York'
    * match contact.companyName == 'Acme Corporation'

  Scenario: Contact with addresses from different states
    * def contact = validContact
    * set contact.addresses[0] = headquartersAddress
    * set contact.addresses[1] = branchAddress
    * match contact.addresses[0].state == 'NY'
    * match contact.addresses[1].state == 'CA'

  Scenario: Contact with addresses using different ZIP formats
    * def contact = validContact
    * def address1 = headquartersAddress
    * set address1.zipCode = '10001'
    * def address2 = branchAddress
    * set address2.zipCode = '90001-1234'
    * set contact.addresses[0] = address1
    * set contact.addresses[1] = address2
    * match contact.addresses[0].zipCode == '#regex \\d{5}'
    * match contact.addresses[1].zipCode == '#regex \\d{5}-\\d{4}'

  Scenario: Contact with international address
    * def contact = validContact
    * def internationalAddress =
      """
      {
        streetAddress: '10 Downing Street',
        city: 'London',
        state: 'England',
        zipCode: '12345',
        country: 'United Kingdom',
        addressType: 'International Office'
      }
      """
    * set contact.addresses[0] = internationalAddress
    * match contact.addresses[0].country == 'United Kingdom'

  Scenario: Contact addresses maintain order
    * def contact = validContact
    * set contact.addresses[0] = headquartersAddress
    * set contact.addresses[1] = branchAddress
    * match contact.addresses[0].addressType == 'Headquarters'
    * match contact.addresses[1].addressType == 'Branch Office'

  Scenario: Negative test - Contact without required fields
    * def invalidContact =
      """
      {
        industry: 'Technology',
        website: 'https://www.acme.com'
      }
      """
    * match invalidContact.companyName == '#notpresent'
    * match invalidContact.mobilePhone == '#notpresent'
    * match invalidContact.subject == '#notpresent'
    * match invalidContact.message == '#notpresent'

  Scenario: Negative test - Address without required fields
    * def invalidAddress =
      """
      {
        country: 'United States',
        addressType: 'Headquarters'
      }
      """
    * match invalidAddress.streetAddress == '#notpresent'
    * match invalidAddress.city == '#notpresent'
    * match invalidAddress.state == '#notpresent'
    * match invalidAddress.zipCode == '#notpresent'

  Scenario: Negative test - Invalid phone formats
    * def contact = validContact
    * set contact.mobilePhone = '123'
    * match contact.mobilePhone != '#regex \\d{10}'

  Scenario: Negative test - Invalid ZIP code format
    * def address = headquartersAddress
    * set address.zipCode = 'ABCDE'
    * match address.zipCode != '#regex \\d{5}(-\\d{4})?'
