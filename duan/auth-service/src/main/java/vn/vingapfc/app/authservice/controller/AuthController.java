
package vn.vingapfc.app.authservice.controller;

import jakarta.validation.Valid;

import vn.vingapfc.app.authservice.dto.RegistrationRequest;
import vn.vingapfc.app.authservice.dto.RegistrationResponse;
import vn.vingapfc.app.authservice.dto.TokenResponse;
import vn.vingapfc.app.authservice.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

        private final AuthService authService;

        public AuthController(AuthService authService) {
                this.authService = authService;
        }

        @PostMapping("/register")
        public ResponseEntity<RegistrationResponse> register(
                        @Valid @RequestBody RegistrationRequest request) {
                RegistrationResponse response = authService.register(request);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(response);
        }

        @PostMapping("/login")
        public ResponseEntity<TokenResponse> login(
                        @Valid @RequestBody RegistrationRequest request) {
                TokenResponse response = authService.login(request);

                return ResponseEntity.ok(response);
        }
}
