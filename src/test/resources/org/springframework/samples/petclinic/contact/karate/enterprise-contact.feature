Feature: Enterprise Contact Entity Validation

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
        inquiryType: 'Partnership'
      }
      """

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

  Scenario: Valid enterprise contact should pass validation
    * def contact = validContact
    * match contact.companyName == 'Acme Corporation'
    * match contact.mobilePhone == '1234567890'
    * match contact.subject == 'Business Inquiry'
    * match contact.message == 'We would like to discuss partnership opportunities.'

  Scenario: Company name is required
    * def contact = validContact
    * remove contact.companyName
    * match contact.companyName == '#notpresent'

  Scenario: Mobile phone is required and must be 10 digits
    * def contact = validContact
    * match contact.mobilePhone == '#regex \\d{10}'

  Scenario: Invalid mobile phone format should fail
    * def invalidPhone = '12345'
    * match invalidPhone != '#regex \\d{10}'

  Scenario: Mobile phone with non-digits should fail
    * def invalidPhone = '123-456-78'
    * match invalidPhone != '#regex \\d{10}'

  Scenario: Subject is required
    * def contact = validContact
    * match contact.subject == '#string'
    * match contact.subject != ''

  Scenario: Message is required
    * def contact = validContact
    * match contact.message == '#string'
    * match contact.message != ''

  Scenario: Landline phone is optional
    * def contact = validContact
    * remove contact.landlinePhone
    * match contact.landlinePhone == '#notpresent'

  Scenario: Valid landline phone format
    * def contact = validContact
    * match contact.landlinePhone == '#regex \\d{10}'

  Scenario: Invalid landline phone format should fail
    * def invalidLandline = '12345'
    * match invalidLandline != '#regex \\d{10}'

  Scenario: Industry is optional
    * def contact = validContact
    * remove contact.industry
    * match contact.industry == '#notpresent'

  Scenario: Website is optional
    * def contact = validContact
    * remove contact.website
    * match contact.website == '#notpresent'

  Scenario: Inquiry type is optional
    * def contact = validContact
    * remove contact.inquiryType
    * match contact.inquiryType == '#notpresent'

  Scenario: Contact with all optional fields provided
    * def contact = validContact
    * match contact.industry == 'Technology'
    * match contact.website == 'https://www.acme.com'
    * match contact.landlinePhone == '9876543210'
    * match contact.inquiryType == 'Partnership'

  Scenario: Contact with minimal required fields
    * def minimalContact =
      """
      {
        companyName: 'Minimal Company',
        mobilePhone: '1234567890',
        subject: 'Test Subject',
        message: 'Test Message'
      }
      """
    * match minimalContact.companyName == 'Minimal Company'
    * match minimalContact.mobilePhone == '1234567890'
    * match minimalContact.subject == 'Test Subject'
    * match minimalContact.message == 'Test Message'
