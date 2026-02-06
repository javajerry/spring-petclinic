/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.contact;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

/**
 * Tests for {@link EnterpriseContact} entity validation.
 *
 * @author Devin AI
 */
class EnterpriseContactTests {

	private Validator validator;

	private Validator createValidator() {
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		return localValidatorFactoryBean;
	}

	@BeforeEach
	void setUp() {
		LocaleContextHolder.setLocale(Locale.ENGLISH);
		validator = createValidator();
	}

	private EnterpriseContact createValidEnterpriseContact() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Acme Corporation");
		contact.setIndustry("Technology");
		contact.setWebsite("https://acme.com");
		contact.setMobilePhone("1234567890");
		contact.setLandlinePhone("0987654321");
		contact.setSubject("Partnership Inquiry");
		contact.setMessage("We would like to discuss a partnership opportunity.");
		contact.setInquiryType("Partnership");
		return contact;
	}

	@Test
	void shouldValidateWhenAllRequiredFieldsProvided() {
		EnterpriseContact contact = createValidEnterpriseContact();

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldNotValidateWhenCompanyNameIsBlank() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setCompanyName("");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("companyName");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldNotValidateWhenCompanyNameIsNull() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setCompanyName(null);

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("companyName");
	}

	@Test
	void shouldNotValidateWhenMobilePhoneIsBlank() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setMobilePhone("");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isNotEmpty();
		assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("mobilePhone"));
	}

	@Test
	void shouldNotValidateWhenMobilePhoneIsInvalidFormat() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setMobilePhone("123");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("mobilePhone");
	}

	@Test
	void shouldNotValidateWhenMobilePhoneContainsNonDigits() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setMobilePhone("123-456-7890");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("mobilePhone");
	}

	@Test
	void shouldValidateWhenLandlinePhoneIsNull() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setLandlinePhone(null);

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldNotValidateWhenLandlinePhoneIsInvalidFormat() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setLandlinePhone("123");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("landlinePhone");
	}

	@Test
	void shouldNotValidateWhenSubjectIsBlank() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setSubject("");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("subject");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldNotValidateWhenMessageIsBlank() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setMessage("");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("message");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldValidateWhenOptionalFieldsAreNull() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Acme Corporation");
		contact.setMobilePhone("1234567890");
		contact.setSubject("Inquiry");
		contact.setMessage("Test message");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldAddAddressToContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = new BusinessAddress();
		address.setStreetAddress("123 Main St");
		address.setCity("Springfield");
		address.setState("IL");
		address.setZipCode("62701");

		contact.addAddress(address);

		assertThat(contact.getAddresses()).hasSize(1);
		assertThat(contact.getAddresses().get(0).getStreetAddress()).isEqualTo("123 Main St");
	}

	@Test
	void shouldNotAddAddressIfNotNew() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = new BusinessAddress();
		address.setId(1);
		address.setStreetAddress("123 Main St");
		address.setCity("Springfield");
		address.setState("IL");
		address.setZipCode("62701");

		contact.addAddress(address);

		assertThat(contact.getAddresses()).isEmpty();
	}

	@Test
	void shouldAddMultipleAddresses() {
		EnterpriseContact contact = createValidEnterpriseContact();

		BusinessAddress headquarters = new BusinessAddress();
		headquarters.setStreetAddress("100 Corporate Blvd");
		headquarters.setCity("New York");
		headquarters.setState("NY");
		headquarters.setZipCode("10001");
		headquarters.setAddressType("Headquarters");

		BusinessAddress branch = new BusinessAddress();
		branch.setStreetAddress("200 Branch Ave");
		branch.setCity("Los Angeles");
		branch.setState("CA");
		branch.setZipCode("90001");
		branch.setAddressType("Branch Office");

		contact.addAddress(headquarters);
		contact.addAddress(branch);

		assertThat(contact.getAddresses()).hasSize(2);
	}

	@Test
	void shouldReturnCorrectGetterValues() {
		EnterpriseContact contact = createValidEnterpriseContact();

		assertThat(contact.getCompanyName()).isEqualTo("Acme Corporation");
		assertThat(contact.getIndustry()).isEqualTo("Technology");
		assertThat(contact.getWebsite()).isEqualTo("https://acme.com");
		assertThat(contact.getMobilePhone()).isEqualTo("1234567890");
		assertThat(contact.getLandlinePhone()).isEqualTo("0987654321");
		assertThat(contact.getSubject()).isEqualTo("Partnership Inquiry");
		assertThat(contact.getMessage()).isEqualTo("We would like to discuss a partnership opportunity.");
		assertThat(contact.getInquiryType()).isEqualTo("Partnership");
	}

	@Test
	void shouldBeNewWhenIdIsNull() {
		EnterpriseContact contact = createValidEnterpriseContact();

		assertThat(contact.isNew()).isTrue();
	}

	@Test
	void shouldNotBeNewWhenIdIsSet() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setId(1);

		assertThat(contact.isNew()).isFalse();
	}

}
