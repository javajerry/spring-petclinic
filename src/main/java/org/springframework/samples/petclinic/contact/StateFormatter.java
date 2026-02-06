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

import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Formatter for US state codes. Converts between 2-letter state abbreviations and their
 * string representations for form binding. Unlike {@code PetTypeFormatter} which uses a
 * repository dependency to fetch pet types from the database, this formatter uses a
 * static list of US states since these don't change and don't need database storage.
 *
 * @author Enterprise Contact Team
 */
@Component
public class StateFormatter implements Formatter<String> {

	private static final List<String> US_STATES = Arrays.asList("AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL",
			"GA", "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS", "MO", "MT", "NE",
			"NV", "NH", "NJ", "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC", "SD", "TN", "TX", "UT", "VT",
			"VA", "WA", "WV", "WI", "WY", "DC");

	/**
	 * Returns the list of valid US state codes.
	 * @return unmodifiable list of 2-letter state abbreviations
	 */
	public static List<String> getUsStates() {
		return US_STATES;
	}

	@Override
	public String print(String state, Locale locale) {
		return (state != null) ? state : "";
	}

	@Override
	public String parse(String text, Locale locale) throws ParseException {
		if (text == null || text.trim().isEmpty()) {
			throw new ParseException("State cannot be empty", 0);
		}

		String upperText = text.trim().toUpperCase();
		if (US_STATES.contains(upperText)) {
			return upperText;
		}
		throw new ParseException("Invalid US state: " + text, 0);
	}

}
