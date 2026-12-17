package com.openclassrooms.mddapi.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.openclassrooms.mddapi.model.User;
import com.openclassrooms.mddapi.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTests {

	private static final String PASSWORD = "Secret-123";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtDecoder jwtDecoder;

	@Test
	void shouldCreateTheAccountWithAHashedPassword() throws Exception {
		String token = tokenOf(register("dave@example.com", "dave", PASSWORD).andExpect(status().isCreated()));

		User saved = userRepository.findById(Long.valueOf(jwtDecoder.decode(token).getSubject())).orElseThrow();
		assertThat(saved.getUsername()).isEqualTo("dave");
		assertThat(saved.getEmail()).isEqualTo("dave@example.com");
		assertThat(saved.getPassword()).isNotEqualTo(PASSWORD);
		assertThat(passwordEncoder.matches(PASSWORD, saved.getPassword())).isTrue();
	}

	@Test
	void shouldReturnATokenValidForSevenDaysThatOpensTheOtherRoutes() throws Exception {
		String token = tokenOf(register("dave@example.com", "dave", PASSWORD));

		Jwt jwt = jwtDecoder.decode(token);
		assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofDays(7));
		mockMvc.perform(get("/api/topics").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk());
	}

	@Test
	void shouldAnswer401WithoutBodyWhenTheTokenIsMissingOrWrong() throws Exception {
		mockMvc.perform(get("/api/topics"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().string(""));
		mockMvc.perform(get("/api/topics").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-token"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().string(""));
	}

	@Test
	void shouldRefuseAnEmailAlreadyUsed() throws Exception {
		register("dave@example.com", "dave", PASSWORD);

		register("dave@example.com", "david", PASSWORD)
				.andExpect(status().isConflict())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value("Cette adresse e-mail est déjà utilisée."));
	}

	@Test
	void shouldRefuseAUsernameAlreadyUsed() throws Exception {
		register("dave@example.com", "dave", PASSWORD);

		register("david@example.com", "dave", PASSWORD)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("Ce nom d'utilisateur est déjà utilisé."));
	}

	@ParameterizedTest
	@MethodSource("invalidRegistrations")
	void shouldRefuseInvalidData(String body) throws Exception {
		postJson("/api/auth/register", body).andExpect(status().isBadRequest());

		assertThat(userRepository.count()).isZero();
	}

	@Test
	void shouldAcceptAPasswordOfExactly72Bytes() throws Exception {
		register("dave@example.com", "dave", "Secret-1" + "é".repeat(32)).andExpect(status().isCreated());
	}

	static Stream<String> invalidRegistrations() {
		return Stream.of(
				body(null, "dave", PASSWORD),
				body("dave.example.com", "dave", PASSWORD),
				body("dave@example.com", " ", PASSWORD),
				body("dave@example.com", "d@ve", PASSWORD),
				body("dave@example.com", "d".repeat(51), PASSWORD),
				body("dave@example.com", "dave", null),
				body("dave@example.com", "dave", "Se-1"),
				body("dave@example.com", "dave", "Secret123"),
				body("dave@example.com", "dave", "secret-123"),
				// 41 characters, so the pattern accepts it, but 74 bytes: too long for BCrypt
				body("dave@example.com", "dave", "Secret-1" + "é".repeat(33)));
	}

	@Test
	void shouldLogInWithTheEmailOrTheUsername() throws Exception {
		register("dave@example.com", "dave", PASSWORD);

		for (String identifier : List.of("dave@example.com", "dave")) {
			String token = tokenOf(login(identifier, PASSWORD).andExpect(status().isOk()));
			mockMvc.perform(get("/api/topics").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
					.andExpect(status().isOk());
		}
	}

	@Test
	void shouldGiveTheSameAnswerForAWrongPasswordAndAnUnknownAccount() throws Exception {
		register("dave@example.com", "dave", PASSWORD);

		for (ResultActions result : List.of(login("dave", "Secret-124"), login("david", PASSWORD))) {
			result.andExpect(status().isUnauthorized())
					.andExpect(jsonPath("$.detail").value("Identifiants incorrects."));
		}
	}

	@Test
	void shouldRefuseAPasswordTooLongForBcryptWithoutFailing() throws Exception {
		register("dave@example.com", "dave", PASSWORD);

		login("dave", PASSWORD + "x".repeat(100)).andExpect(status().isUnauthorized());
	}

	@Test
	void shouldRefuseALoginWithoutIdentifier() throws Exception {
		login(null, PASSWORD).andExpect(status().isBadRequest());
	}

	private ResultActions login(String identifier, String password) throws Exception {
		return postJson("/api/auth/login",
				"{\"identifier\": %s, \"password\": %s}".formatted(quoted(identifier), quoted(password)));
	}

	private ResultActions register(String email, String username, String password) throws Exception {
		return postJson("/api/auth/register", body(email, username, password));
	}

	private ResultActions postJson(String url, String body) throws Exception {
		return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private static String body(String email, String username, String password) {
		return "{\"email\": %s, \"username\": %s, \"password\": %s}".formatted(quoted(email), quoted(username), quoted(password));
	}

	private static String quoted(String value) {
		return value == null ? "null" : "\"" + value + "\"";
	}

	private static String tokenOf(ResultActions result) throws Exception {
		return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.token");
	}

}
