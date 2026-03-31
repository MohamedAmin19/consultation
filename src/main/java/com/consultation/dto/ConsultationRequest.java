package com.consultation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ConsultationRequest(
		@NotBlank String fullName,
		@NotBlank @Email String email,
		@NotBlank String phoneNumber,
		@NotBlank String location,
		@NotBlank String treatmentNeeded) {
}
