package com.openclassrooms.mddapi.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Body of {@code POST /api/auth/login}: the e-mail or the username, and the password.
 */
public record LoginRequest(

		@NotBlank(message = "L'e-mail ou le nom d'utilisateur est obligatoire.")
		String identifier,

		@NotBlank(message = "Le mot de passe est obligatoire.")
		String password) {
}
