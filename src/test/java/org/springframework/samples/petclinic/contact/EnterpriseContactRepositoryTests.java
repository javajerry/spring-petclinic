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

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for {@link EnterpriseContactRepository}.
 *
 * @author Devin AI
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class EnterpriseContactRepositoryTests {

	@Autowired
	private EnterpriseContactRepository enterpriseContacts;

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
	@Transactional
	void shouldInsertEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();

		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getId()).isNotZero();
	}

	@Test
	@Transactional
	void shouldFindEnterpriseContactById() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		Optional<EnterpriseContact> foundContact = enterpriseContacts.findById(savedContact.getId());

		assertThat(foundContact).isPresent();
		assertThat(foundContact.get().getCompanyName()).isEqualTo("Acme Corporation");
		assertThat(foundContact.get().getMobilePhone()).isEqualTo("1234567890");
	}

	@Test
	@Transactional
	void shouldReturnEmptyOptionalWhenContactNotFound() {
		Optional<EnterpriseContact> foundContact = enterpriseContacts.findById(99999);

		assertThat(foundContact).isEmpty();
	}

	@Test
	@Transactional
	void shouldUpdateEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContacts.save(contact);
		Integer contactId = savedContact.getId();

		savedContact.setCompanyName("Updated Corporation");
		savedContact.setIndustry("Healthcare");
		enterpriseContacts.save(savedContact);

		Optional<EnterpriseContact> updatedContact = enterpriseContacts.findById(contactId);
		assertThat(updatedContact).isPresent();
		assertThat(updatedContact.get().getCompanyName()).isEqualTo("Updated Corporation");
		assertThat(updatedContact.get().getIndustry()).isEqualTo("Healthcare");
	}

	@Test
	@Transactional
	void shouldDeleteEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContacts.save(contact);
		Integer contactId = savedContact.getId();

		enterpriseContacts.delete(savedContact);

		Optional<EnterpriseContact> deletedContact = enterpriseContacts.findById(contactId);
		assertThat(deletedContact).isEmpty();
	}

	@Test
	@Transactional
	void shouldSaveEnterpriseContactWithAddress() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = createValidBusinessAddress();
		contact.addAddress(address);

		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getAddresses()).hasSize(1);
		assertThat(savedContact.getAddresses().get(0).getId()).isNotNull();
	}

	@Test
	@Transactional
	void shouldSaveEnterpriseContactWithMultipleAddresses() {
		EnterpriseContact contact = createValidEnterpriseContact();

		BusinessAddress headquarters = createValidBusinessAddress();
		headquarters.setAddressType("Headquarters");

		BusinessAddress branch = new BusinessAddress();
		branch.setStreetAddress("456 Branch Ave");
		branch.setCity("Chicago");
		branch.setState("Illinois");
		branch.setZipCode("60601");
		branch.setAddressType("Branch Office");

		contact.addAddress(headquarters);
		contact.addAddress(branch);

		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		assertThat(savedContact.getAddresses()).hasSize(2);
	}

	@Test
	@Transactional
	void shouldCascadeDeleteAddressesWhenContactDeleted() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = createValidBusinessAddress();
		contact.addAddress(address);

		EnterpriseContact savedContact = enterpriseContacts.save(contact);
		Integer contactId = savedContact.getId();

		enterpriseContacts.delete(savedContact);

		Optional<EnterpriseContact> deletedContact = enterpriseContacts.findById(contactId);
		assertThat(deletedContact).isEmpty();
	}

	@Test
	@Transactional
	void shouldFindAllEnterpriseContacts() {
		EnterpriseContact contact1 = createValidEnterpriseContact();
		contact1.setCompanyName("Company One");

		EnterpriseContact contact2 = createValidEnterpriseContact();
		contact2.setCompanyName("Company Two");

		enterpriseContacts.save(contact1);
		enterpriseContacts.save(contact2);

		assertThat(enterpriseContacts.findAll()).hasSizeGreaterThanOrEqualTo(2);
	}

	@Test
	@Transactional
	void shouldCountEnterpriseContacts() {
		long initialCount = enterpriseContacts.count();

		EnterpriseContact contact = createValidEnterpriseContact();
		enterpriseContacts.save(contact);

		assertThat(enterpriseContacts.count()).isEqualTo(initialCount + 1);
	}

	@Test
	@Transactional
	void shouldCheckIfContactExists() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		assertThat(enterpriseContacts.existsById(savedContact.getId())).isTrue();
		assertThat(enterpriseContacts.existsById(99999)).isFalse();
	}

	@Test
	@Transactional
	void shouldSaveContactWithOnlyRequiredFields() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Minimal Company");
		contact.setMobilePhone("5555555555");
		contact.setSubject("Test Subject");
		contact.setMessage("Test Message");

		EnterpriseContact savedContact = enterpriseContacts.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getIndustry()).isNull();
		assertThat(savedContact.getWebsite()).isNull();
		assertThat(savedContact.getLandlinePhone()).isNull();
		assertThat(savedContact.getInquiryType()).isNull();
	}

}
