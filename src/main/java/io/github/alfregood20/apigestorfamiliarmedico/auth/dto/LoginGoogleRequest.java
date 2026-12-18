package io.github.alfregood20.apigestorfamiliarmedico.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginGoogleRequest(
        @NotBlank(message = "Es obligatorio")
        String idToken
) {
}
