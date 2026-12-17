package com.openclassrooms.mddapi.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.openclassrooms.mddapi.dto.LoginRequest;
import com.openclassrooms.mddapi.dto.RegisterRequest;
import com.openclassrooms.mddapi.model.User;
import com.openclassrooms.mddapi.repository.UserRepository;

@Service
public class AuthService implements IAuthService {

	private static final Duration TOKEN_LIFETIME = Duration.ofDays(7);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtEncoder = jwtEncoder;
	}

	@Override
	public String register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette adresse e-mail est déjà utilisée.");
		}
		if (userRepository.existsByUsername(request.username())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur est déjà utilisé.");
		}
		User user = new User();
		user.setEmail(request.email());
		user.setUsername(request.username());
		user.setPassword(passwordEncoder.encode(request.password()));
		// shortcut: two sign-ups with the same e-mail at the same instant end in a 500 (unique index) instead of a 409, fine for the MVP
		return createToken(userRepository.save(user));
	}

	@Override
	public String login(LoginRequest request) {
		// a username has no "@", so the identifier matches one account at most
		return userRepository.findByEmailOrUsername(request.identifier(), request.identifier())
				.filter(user -> passwordEncoder.matches(request.password(), user.getPassword()))
				.map(this::createToken)
				// the same message whether the account or the password is wrong
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects."));
	}

	private String createToken(User user) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				// the id and not the e-mail: changing the e-mail in the profile does not log the user out
				.subject(user.getId().toString())
				.issuedAt(now)
				.expiresAt(now.plus(TOKEN_LIFETIME))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
