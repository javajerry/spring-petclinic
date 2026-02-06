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
 * Tests for {@link BusinessAddress} entity validation.
 *
 * @author Devin AI
 */
class BusinessAddressTests {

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

	private BusinessAddress createValidBusinessAddress() {
		BusinessAddress address = new BusinessAddress();
		address.setStreetAddress("123 Main Street");
		address.setCity("Springfield");
		address.setState("Illinois");
		address.setZipCode("62701");
		address.setCountry("United States");
		address.setAddressType("Headquarters");
		return address;
	}

	@Test
	void shouldValidateWhenAllRequiredFieldsProvided() {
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
	void shouldNotValidateWhenStreetAddressIsNull() {
		BusinessAddress address = createValidBusinessAddress();
		address.setStreetAddress(null);

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("streetAddress");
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
	void shouldNotValidateWhenCityIsNull() {
		BusinessAddress address = createValidBusinessAddress();
		address.setCity(null);

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("city");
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
	void shouldNotValidateWhenStateIsNull() {
		BusinessAddress address = createValidBusinessAddress();
		address.setState(null);

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSize(1);
		ConstraintViolation<BusinessAddress> violation = violations.iterator().next();
		assertThat(violation.getPropertyPath()).hasToString("state");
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
	void shouldNotValidateWhenZipCodeHasInvalidZipPlus4Format() {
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
	void shouldAllowChangingCountry() {
		BusinessAddress address = createValidBusinessAddress();
		address.setCountry("Canada");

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
	void shouldAcceptVariousAddressTypes() {
		BusinessAddress address = createValidBusinessAddress();

		address.setAddressType("Headquarters");
		assertThat(address.getAddressType()).isEqualTo("Headquarters");

		address.setAddressType("Branch Office");
		assertThat(address.getAddressType()).isEqualTo("Branch Office");

		address.setAddressType("Billing");
		assertThat(address.getAddressType()).isEqualTo("Billing");

		address.setAddressType("Shipping");
		assertThat(address.getAddressType()).isEqualTo("Shipping");
	}

	@Test
	void shouldReturnCorrectGetterValues() {
		BusinessAddress address = createValidBusinessAddress();

		assertThat(address.getStreetAddress()).isEqualTo("123 Main Street");
		assertThat(address.getCity()).isEqualTo("Springfield");
		assertThat(address.getState()).isEqualTo("Illinois");
		assertThat(address.getZipCode()).isEqualTo("62701");
		assertThat(address.getCountry()).isEqualTo("United States");
		assertThat(address.getAddressType()).isEqualTo("Headquarters");
	}

	@Test
	void shouldBeNewWhenIdIsNull() {
		BusinessAddress address = createValidBusinessAddress();

		assertThat(address.isNew()).isTrue();
	}

	@Test
	void shouldNotBeNewWhenIdIsSet() {
		BusinessAddress address = createValidBusinessAddress();
		address.setId(1);

		assertThat(address.isNew()).isFalse();
	}

	@Test
	void shouldNotValidateWhenMultipleRequiredFieldsAreBlank() {
		BusinessAddress address = new BusinessAddress();
		address.setStreetAddress("");
		address.setCity("");
		address.setState("");
		address.setZipCode("");

		Set<ConstraintViolation<BusinessAddress>> violations = validator.validate(address);

		assertThat(violations).hasSizeGreaterThanOrEqualTo(4);
	}

}
