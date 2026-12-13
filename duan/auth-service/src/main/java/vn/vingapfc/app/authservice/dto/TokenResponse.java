
package vn.vingapfc.app.authservice.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn) {
}
