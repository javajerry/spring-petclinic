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
 * Unit tests for {@link BusinessAddress} entity validation.
 */
class BusinessAddressValidationTests {

	private Validator validator;

	@BeforeEach
	void setUp() {
		LocaleContextHolder.setLocale(Locale.ENGLISH);
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		this.validator = localValidatorFactoryBean;
	}

	private BusinessAddress createValidBusinessAddress() {
		BusinessAddress address = new BusinessAddress();
		address.setStreetAddress("123 Main Street");
		address.setCity("New York");
		address.setState("NY");
		address.setZipCode("10001");
		return address;
	}

	@Test
	void shouldValidateWhenAllRequiredFieldsAreProvided() {
		BusinessAddress address = createValidBusinessAddress();

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldNotValidateWhenStreetAddressIsBlank() {
		BusinessAddress address = createValidBusinessAddress();
		address.setStreetAddress("");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("streetAddress");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldNotValidateWhenCityIsBlank() {
		BusinessAddress address = createValidBusinessAddress();
		address.setCity("");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("city");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldNotValidateWhenStateIsBlank() {
		BusinessAddress address = createValidBusinessAddress();
		address.setState("");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("state");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	@Test
	void shouldNotValidateWhenZipCodeIsBlank() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isNotEmpty();
		assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("zipCode"));
	}

	@Test
	void shouldValidateWhenZipCodeIs5Digits() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("12345");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldValidateWhenZipCodeIsZipPlus4Format() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("12345-6789");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldNotValidateWhenZipCodeIsInvalidFormat() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("1234");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("zipCode");
	}

	@Test
	void shouldNotValidateWhenZipCodeContainsLetters() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("1234A");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("zipCode");
	}

	@Test
	void shouldNotValidateWhenZipPlus4FormatIsInvalid() {
		BusinessAddress address = createValidBusinessAddress();
		address.setZipCode("12345-67");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("zipCode");
	}

	@Test
	void shouldHaveDefaultCountryAsUnitedStates() {
		BusinessAddress address = new BusinessAddress();

		assertThat(address.getCountry()).isEqualTo("United States");
	}

	@Test
	void shouldValidateWhenCountryIsProvided() {
		BusinessAddress address = createValidBusinessAddress();
		address.setCountry("Canada");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
		assertThat(address.getCountry()).isEqualTo("Canada");
	}

	@Test
	void shouldValidateWhenAddressTypeIsNull() {
		BusinessAddress address = createValidBusinessAddress();
		address.setAddressType(null);

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
	}

	@Test
	void shouldValidateWhenAddressTypeIsProvided() {
		BusinessAddress address = createValidBusinessAddress();
		address.setAddressType("Headquarters");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).isEmpty();
		assertThat(address.getAddressType()).isEqualTo("Headquarters");
	}

	@Test
	void shouldReportMultipleViolationsWhenMultipleFieldsAreInvalid() {
		BusinessAddress address = new BusinessAddress();
		address.setZipCode("invalid");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(4);
		assertThat(violations).extracting(v -> v.getPropertyPath().toString())
			.containsExactlyInAnyOrder("streetAddress", "city", "state", "zipCode");
	}

}
