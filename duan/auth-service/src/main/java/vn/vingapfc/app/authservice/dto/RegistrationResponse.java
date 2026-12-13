
package vn.vingapfc.app.authservice.dto;

import java.util.UUID;

public record RegistrationResponse(
        UUID id,
        String username) {
}
