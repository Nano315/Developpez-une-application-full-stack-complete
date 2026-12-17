package com.openclassrooms.mddapi.service;

import com.openclassrooms.mddapi.dto.RegisterRequest;

public interface IAuthService {

	/**
	 * Creates the account, then returns a token so that the new user is logged in right away.
	 *
	 * @throws org.springframework.web.server.ResponseStatusException 409 if the e-mail or the username is taken
	 */
	String register(RegisterRequest request);

}
