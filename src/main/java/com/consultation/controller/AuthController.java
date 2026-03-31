package com.consultation.controller;

import com.consultation.dto.LoginRequest;
import com.consultation.dto.LoginResponse;
import com.consultation.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final JwtService jwtService;
	private final String adminUsername;
	private final byte[] adminPasswordUtf8;

	public AuthController(
			JwtService jwtService,
			@Value("${admin.username}") String adminUsername,
			@Value("${admin.password}") String adminPassword) {
		this.jwtService = jwtService;
		this.adminUsername = adminUsername;
		this.adminPasswordUtf8 = adminPassword.getBytes(StandardCharsets.UTF_8);
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body) {
		if (!adminUsername.equals(body.username())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
		}
		byte[] provided = body.password().getBytes(StandardCharsets.UTF_8);
		if (!MessageDigest.isEqual(adminPasswordUtf8, provided)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
		}
		String token = jwtService.generateToken(body.username());
		return ResponseEntity.ok(LoginResponse.of(token));
	}
}
