package com.consultation;

import com.google.cloud.firestore.Firestore;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestFirestoreStubConfig {

	@Bean
	@Primary
	public Firestore firestore() {
		return Mockito.mock(Firestore.class);
	}
}
