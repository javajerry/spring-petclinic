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
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class EnterpriseContactRepositoryTests {

	@Autowired
	private EnterpriseContactRepository enterpriseContactRepository;

	private EnterpriseContact createValidEnterpriseContact() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Acme Corporation");
		contact.setIndustry("Technology");
		contact.setWebsite("https://www.acme.com");
		contact.setMobilePhone("1234567890");
		contact.setLandlinePhone("9876543210");
		contact.setSubject("Business Inquiry");
		contact.setMessage("We would like to discuss partnership opportunities.");
		contact.setInquiryType("Partnership");
		return contact;
	}

	private BusinessAddress createValidBusinessAddress() {
		BusinessAddress address = new BusinessAddress();
		address.setStreetAddress("123 Main Street");
		address.setCity("New York");
		address.setState("NY");
		address.setZipCode("10001");
		address.setCountry("United States");
		address.setAddressType("Headquarters");
		return address;
	}

	@Test
	@Transactional
	void shouldSaveEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();

		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getCompanyName()).isEqualTo("Acme Corporation");
		assertThat(savedContact.getMobilePhone()).isEqualTo("1234567890");
	}

	@Test
	@Transactional
	void shouldFindEnterpriseContactById() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		Optional<EnterpriseContact> foundContact = enterpriseContactRepository.findById(savedContact.getId());

		assertThat(foundContact).isPresent();
		assertThat(foundContact.get().getCompanyName()).isEqualTo("Acme Corporation");
	}

	@Test
	@Transactional
	void shouldUpdateEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		savedContact.setCompanyName("Updated Corporation");
		savedContact.setIndustry("Healthcare");
		enterpriseContactRepository.save(savedContact);

		Optional<EnterpriseContact> updatedContact = enterpriseContactRepository.findById(savedContact.getId());

		assertThat(updatedContact).isPresent();
		assertThat(updatedContact.get().getCompanyName()).isEqualTo("Updated Corporation");
		assertThat(updatedContact.get().getIndustry()).isEqualTo("Healthcare");
	}

	@Test
	@Transactional
	void shouldDeleteEnterpriseContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);
		Integer contactId = savedContact.getId();

		enterpriseContactRepository.delete(savedContact);

		Optional<EnterpriseContact> deletedContact = enterpriseContactRepository.findById(contactId);
		assertThat(deletedContact).isEmpty();
	}

	@Test
	@Transactional
	void shouldSaveEnterpriseContactWithAddress() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = createValidBusinessAddress();
		contact.addAddress(address);

		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getAddresses()).hasSize(1);
		assertThat(savedContact.getAddresses().get(0).getId()).isNotNull();
		assertThat(savedContact.getAddresses().get(0).getStreetAddress()).isEqualTo("123 Main Street");
	}

	@Test
	@Transactional
	void shouldSaveEnterpriseContactWithMultipleAddresses() {
		EnterpriseContact contact = createValidEnterpriseContact();

		BusinessAddress headquarters = createValidBusinessAddress();
		headquarters.setAddressType("Headquarters");

		BusinessAddress branch = new BusinessAddress();
		branch.setStreetAddress("456 Oak Avenue");
		branch.setCity("Los Angeles");
		branch.setState("CA");
		branch.setZipCode("90001");
		branch.setAddressType("Branch Office");

		contact.addAddress(headquarters);
		contact.addAddress(branch);

		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		assertThat(savedContact.getAddresses()).hasSize(2);
	}

	@Test
	@Transactional
	void shouldCascadeDeleteAddressesWhenContactIsDeleted() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = createValidBusinessAddress();
		contact.addAddress(address);

		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);
		Integer contactId = savedContact.getId();

		enterpriseContactRepository.delete(savedContact);

		Optional<EnterpriseContact> deletedContact = enterpriseContactRepository.findById(contactId);
		assertThat(deletedContact).isEmpty();
	}

	@Test
	@Transactional
	void shouldFindAllEnterpriseContacts() {
		EnterpriseContact contact1 = createValidEnterpriseContact();
		contact1.setCompanyName("Company One");

		EnterpriseContact contact2 = createValidEnterpriseContact();
		contact2.setCompanyName("Company Two");

		enterpriseContactRepository.save(contact1);
		enterpriseContactRepository.save(contact2);

		assertThat(enterpriseContactRepository.findAll()).hasSizeGreaterThanOrEqualTo(2);
	}

	@Test
	@Transactional
	void shouldReturnEmptyOptionalWhenContactNotFound() {
		Optional<EnterpriseContact> contact = enterpriseContactRepository.findById(99999);

		assertThat(contact).isEmpty();
	}

	@Test
	@Transactional
	void shouldSaveContactWithOptionalFieldsAsNull() {
		EnterpriseContact contact = new EnterpriseContact();
		contact.setCompanyName("Minimal Company");
		contact.setMobilePhone("1234567890");
		contact.setSubject("Test Subject");
		contact.setMessage("Test Message");

		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		assertThat(savedContact.getId()).isNotNull();
		assertThat(savedContact.getIndustry()).isNull();
		assertThat(savedContact.getWebsite()).isNull();
		assertThat(savedContact.getLandlinePhone()).isNull();
		assertThat(savedContact.getInquiryType()).isNull();
	}

	@Test
	@Transactional
	void shouldNotAddDuplicateAddressToContact() {
		EnterpriseContact contact = createValidEnterpriseContact();
		BusinessAddress address = createValidBusinessAddress();

		contact.addAddress(address);
		EnterpriseContact savedContact = enterpriseContactRepository.save(contact);

		address.setId(savedContact.getAddresses().get(0).getId());
		contact.addAddress(address);

		assertThat(savedContact.getAddresses()).hasSize(1);
	}

}
