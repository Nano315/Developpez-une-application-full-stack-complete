package com.openclassrooms.mddapi.dto;

/**
 * Answer of the sign-up and login routes: the token to send in the {@code Authorization} header.
 */
public record TokenResponse(String token) {
}
