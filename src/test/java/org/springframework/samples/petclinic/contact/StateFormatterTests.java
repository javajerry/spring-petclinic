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

import java.text.ParseException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link StateFormatter}
 *
 * @author Enterprise Contact Team
 */
class StateFormatterTests {

	private StateFormatter stateFormatter;

	@BeforeEach
	void setup() {
		this.stateFormatter = new StateFormatter();
	}

	@Test
	void testPrintWithValidState() {
		String result = this.stateFormatter.print("NY", Locale.ENGLISH);
		assertThat(result).isEqualTo("NY");
	}

	@Test
	void testPrintWithNullState() {
		String result = this.stateFormatter.print(null, Locale.ENGLISH);
		assertThat(result).isEqualTo("");
	}

	@Test
	void shouldParseValidStateUppercase() throws ParseException {
		String state = stateFormatter.parse("NY", Locale.ENGLISH);
		assertThat(state).isEqualTo("NY");
	}

	@Test
	void shouldParseValidStateLowercase() throws ParseException {
		String state = stateFormatter.parse("ny", Locale.ENGLISH);
		assertThat(state).isEqualTo("NY");
	}

	@Test
	void shouldParseValidStateMixedCase() throws ParseException {
		String state = stateFormatter.parse("Ny", Locale.ENGLISH);
		assertThat(state).isEqualTo("NY");
	}

	@Test
	void shouldParseValidStateWithWhitespace() throws ParseException {
		String state = stateFormatter.parse("  CA  ", Locale.ENGLISH);
		assertThat(state).isEqualTo("CA");
	}

	@Test
	void shouldParseDC() throws ParseException {
		String state = stateFormatter.parse("dc", Locale.ENGLISH);
		assertThat(state).isEqualTo("DC");
	}

	@Test
	void shouldThrowParseExceptionForInvalidState() {
		Assertions.assertThrows(ParseException.class, () -> {
			stateFormatter.parse("XX", Locale.ENGLISH);
		});
	}

	@Test
	void shouldThrowParseExceptionForEmptyString() {
		Assertions.assertThrows(ParseException.class, () -> {
			stateFormatter.parse("", Locale.ENGLISH);
		});
	}

	@Test
	void shouldThrowParseExceptionForWhitespaceOnly() {
		Assertions.assertThrows(ParseException.class, () -> {
			stateFormatter.parse("   ", Locale.ENGLISH);
		});
	}

	@Test
	void shouldThrowParseExceptionForNull() {
		Assertions.assertThrows(ParseException.class, () -> {
			stateFormatter.parse(null, Locale.ENGLISH);
		});
	}

	@Test
	void shouldContainAll50StatesAndDC() {
		List<String> states = StateFormatter.getUsStates();
		assertThat(states).hasSize(51);
		assertThat(states).contains("AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA", "HI", "ID", "IL", "IN",
				"IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH", "NJ", "NM",
				"NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC", "SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV",
				"WI", "WY", "DC");
	}

	@Test
	void shouldParseAllValidStates() throws ParseException {
		List<String> states = StateFormatter.getUsStates();
		for (String state : states) {
			String parsed = stateFormatter.parse(state, Locale.ENGLISH);
			assertThat(parsed).isEqualTo(state);
		}
	}

}
