package com.consultation.controller;

import com.consultation.dto.ConsultationRequest;
import com.consultation.dto.ConsultationResponse;
import com.consultation.dto.PagedResponse;
import com.consultation.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

	private final ConsultationService consultationService;

	public ConsultationController(ConsultationService consultationService) {
		this.consultationService = consultationService;
	}

	@PostMapping
	public ResponseEntity<?> create(@Valid @RequestBody ConsultationRequest request) {
		try {
			ConsultationResponse created = consultationService.create(request);
			return ResponseEntity.status(HttpStatus.CREATED).body(created);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", "Failed to save consultation"));
		}
	}

	@GetMapping
	public ResponseEntity<?> list(
			@RequestParam(required = false) String name,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "20") int size) {
		try {
			PagedResponse<ConsultationResponse> result = consultationService.findPage(name, page, size);
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", "Failed to load consultations"));
		}
	}
}
