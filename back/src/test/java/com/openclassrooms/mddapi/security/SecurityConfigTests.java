package com.openclassrooms.mddapi.security;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SecurityConfigTests {

	@Test
	void shouldRefuseToStartWithASecretShorterThan32Bytes() {
		assertThatThrownBy(() -> new SecurityConfig("x".repeat(31)))
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("MDD_JWT_SECRET");
		assertThatCode(() -> new SecurityConfig("x".repeat(32))).doesNotThrowAnyException();
	}

}
