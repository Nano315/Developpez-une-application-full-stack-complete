package com.openclassrooms.mddapi.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /api/auth/register}.
 */
public record RegisterRequest(

		@NotBlank(message = "L'e-mail est obligatoire.")
		@Email(message = "L'e-mail n'est pas valide.")
		@Size(max = 255, message = "L'e-mail ne doit pas dépasser 255 caractères.")
		String email,

		@NotBlank(message = "Le nom d'utilisateur est obligatoire.")
		@Size(max = 50, message = "Le nom d'utilisateur ne doit pas dépasser 50 caractères.")
		// an identifier with "@" is then always an e-mail: the login never hesitates between two accounts
		@Pattern(regexp = "[^@]*", message = "Le nom d'utilisateur ne doit pas contenir « @ ».")
		String username,

		@NotNull(message = "Le mot de passe est obligatoire.")
		@Pattern(regexp = RegisterRequest.PASSWORD_RULES,
				message = "Le mot de passe doit faire au moins 8 caractères, avec un chiffre, une minuscule, une majuscule et un caractère spécial.")
		String password) {

	// a digit, a lowercase letter, an uppercase letter, a character that is neither a letter, a digit nor a space
	private static final String PASSWORD_RULES = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).{8,72}$";

	// BCrypt reads 72 bytes at most, and an accented letter takes two of them
	@AssertTrue(message = "Le mot de passe ne doit pas dépasser 72 octets.")
	boolean isPasswordWithinBcryptLimit() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}

}
