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
 * Unit tests for {@link EnterpriseContact} entity validation.
 */
class EnterpriseContactValidationTests {

	private Validator validator;

	@BeforeEach
	void setUp() {
		LocaleContextHolder.setLocale(Locale.ENGLISH);
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		this.validator = localValidatorFactoryBean;
	}

	private EnterpriseContact createValidEnterpriseContact() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Acme Corporation");
		contact.setMobilePhone("1234567890");
		contact.setSubject("Business Inquiry");
		contact.setMessage("We would like to discuss partnership opportunities.");
		return contact;
	}

	@Test
	void shouldValidateWhenAllRequiredFieldsAreProvided() {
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
		contact.setMobilePhone("12345");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("mobilePhone");
	}

	@Test
	void shouldNotValidateWhenMobilePhoneContainsNonDigits() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setMobilePhone("123-456-78");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("mobilePhone");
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
	void shouldValidateWhenLandlinePhoneIsNull() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setLandlinePhone(null);

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldValidateWhenLandlinePhoneIsValidFormat() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setLandlinePhone("9876543210");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldNotValidateWhenLandlinePhoneIsInvalidFormat() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setLandlinePhone("12345");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(1);
		ConstraintViolation<EnterpriseContact> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("landlinePhone");
	}

	@Test
	void shouldValidateWhenOptionalFieldsAreNull() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setIndustry(null);
		contact.setWebsite(null);
		contact.setInquiryType(null);

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldValidateWhenOptionalFieldsAreProvided() {
		EnterpriseContact contact = createValidEnterpriseContact();
		contact.setIndustry("Technology");
		contact.setWebsite("https://www.acme.com");
		contact.setInquiryType("Partnership");
		contact.setLandlinePhone("5551234567");

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldReportMultipleViolationsWhenMultipleFieldsAreInvalid() {
		EnterpriseContact contact = new EnterpriseContact();

		Set<ConstraintViolation<EnterpriseContact>> violations = validator.validate(contact);

		assertThat(violations).hasSize(4);
		assertThat(violations).extracting(v -> v.getPropertyPath().toString())
			.containsExactlyInAnyOrder("companyName", "mobilePhone", "subject", "message");
	}

}
