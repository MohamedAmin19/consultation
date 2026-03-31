package com.consultation.dto;

public record ConsultationResponse(
		String id,
		String fullName,
		String email,
		String phoneNumber,
		String location,
		String treatmentNeeded,
		String createdAt) {
}
