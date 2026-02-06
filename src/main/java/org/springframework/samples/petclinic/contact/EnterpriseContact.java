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

import java.util.ArrayList;
import java.util.List;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Simple JavaBean domain object representing an enterprise contact inquiry.
 */
@Entity
@Table(name = "enterprise_contacts")
public class EnterpriseContact extends BaseEntity {

	@Column(name = "company_name")
	@NotBlank
	private String companyName;

	@Column(name = "industry")
	private String industry;

	@Column(name = "website")
	private String website;

	@Column(name = "mobile_phone")
	@NotBlank
	@Pattern(regexp = "\\d{10}", message = "{mobile.invalid}")
	private String mobilePhone;

	@Column(name = "landline_phone")
	@Pattern(regexp = "\\d{10}", message = "{landline.invalid}")
	private String landlinePhone;

	@Column(name = "subject")
	@NotBlank
	private String subject;

	@Column(name = "message")
	@NotBlank
	private String message;

	@Column(name = "inquiry_type")
	private String inquiryType;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "enterprise_contact_id")
	@OrderBy("id")
	private final List<BusinessAddress> addresses = new ArrayList<>();

	public String getCompanyName() {
		return this.companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getIndustry() {
		return this.industry;
	}

	public void setIndustry(String industry) {
		this.industry = industry;
	}

	public String getWebsite() {
		return this.website;
	}

	public void setWebsite(String website) {
		this.website = website;
	}

	public String getMobilePhone() {
		return this.mobilePhone;
	}

	public void setMobilePhone(String mobilePhone) {
		this.mobilePhone = mobilePhone;
	}

	public String getLandlinePhone() {
		return this.landlinePhone;
	}

	public void setLandlinePhone(String landlinePhone) {
		this.landlinePhone = landlinePhone;
	}

	public String getSubject() {
		return this.subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getMessage() {
		return this.message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getInquiryType() {
		return this.inquiryType;
	}

	public void setInquiryType(String inquiryType) {
		this.inquiryType = inquiryType;
	}

	public List<BusinessAddress> getAddresses() {
		return this.addresses;
	}

	public void addAddress(BusinessAddress address) {
		if (address.isNew()) {
			getAddresses().add(address);
		}
	}

}
