package com.consultation.service;

import com.consultation.dto.ConsultationRequest;
import com.consultation.dto.ConsultationResponse;
import com.consultation.dto.PagedResponse;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ConsultationService {

	private static final String COLLECTION = "consultations";
	private static final int MAX_PAGE_SIZE = 100;

	private final Firestore firestore;

	public ConsultationService(Firestore firestore) {
		this.firestore = firestore;
	}

	public ConsultationResponse create(ConsultationRequest request) throws Exception {
		var ref = firestore.collection(COLLECTION).document();
		String createdAt = Instant.now().toString();
		Map<String, Object> data = new HashMap<>();
		data.put("fullName", request.fullName());
		data.put("email", request.email());
		data.put("phoneNumber", request.phoneNumber());
		data.put("location", request.location());
		data.put("treatmentNeeded", request.treatmentNeeded());
		data.put("createdAt", createdAt);
		ref.set(data).get();
		return new ConsultationResponse(
				ref.getId(),
				request.fullName(),
				request.email(),
				request.phoneNumber(),
				request.location(),
				request.treatmentNeeded(),
				createdAt);
	}

	public PagedResponse<ConsultationResponse> findPage(String nameFilter, int page, int size) throws Exception {
		int p = Math.max(1, page);
		int s = Math.min(MAX_PAGE_SIZE, Math.max(1, size));

		var snapshot = firestore.collection(COLLECTION).get().get();
		String needle = StringUtils.hasText(nameFilter) ? nameFilter.trim() : null;
		List<ConsultationResponse> filtered = snapshot.getDocuments().stream()
				.map(this::toResponse)
				.filter(r -> needle == null || matchesFullName(r.fullName(), needle))
				.sorted(Comparator.comparing(ConsultationResponse::createdAt, Comparator.nullsLast(Comparator.reverseOrder())))
				.toList();

		long total = filtered.size();
		int from = (p - 1) * s;
		if (from >= total) {
			return PagedResponse.of(List.of(), total, p, s);
		}
		int to = Math.min(from + s, (int) total);
		return PagedResponse.of(filtered.subList(from, to), total, p, s);
	}

	private static boolean matchesFullName(String fullName, String needle) {
		if (fullName == null) {
			return false;
		}
		return fullName.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
	}

	private ConsultationResponse toResponse(DocumentSnapshot doc) {
		String createdAt = formatCreatedAt(doc.get("createdAt"));
		return new ConsultationResponse(
				doc.getId(),
				doc.getString("fullName"),
				doc.getString("email"),
				doc.getString("phoneNumber"),
				doc.getString("location"),
				doc.getString("treatmentNeeded"),
				createdAt);
	}

	private static String formatCreatedAt(Object value) {
		if (value instanceof Timestamp ts) {
			return ts.toDate().toInstant().toString();
		}
		if (value instanceof String s) {
			return s;
		}
		return null;
	}
}
