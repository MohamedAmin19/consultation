package com.consultation.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;

@Configuration
@Profile("!test")
public class FirebaseConfig {

	@Value("${firebase.project-id}")
	private String projectId;

	@Value("${firebase.credentials-path:}")
	private String credentialsPath;

	private final ResourceLoader resourceLoader;

	public FirebaseConfig(ResourceLoader resourceLoader) {
		this.resourceLoader = resourceLoader;
	}

	@Bean
	public FirebaseApp firebaseApp() throws IOException {
		if (FirebaseApp.getApps().isEmpty()) {
			GoogleCredentials credentials = resolveCredentials();
			FirebaseOptions options = FirebaseOptions.builder()
					.setCredentials(credentials)
					.setProjectId(projectId)
					.build();
			return FirebaseApp.initializeApp(options);
		}
		return FirebaseApp.getInstance();
	}

	private GoogleCredentials resolveCredentials() throws IOException {
		if (StringUtils.hasText(credentialsPath)) {
			String location = resolveCredentialsResourceLocation(credentialsPath.trim());
			try (InputStream in = resourceLoader.getResource(location).getInputStream()) {
				return GoogleCredentials.fromStream(in);
			}
		}
		return GoogleCredentials.getApplicationDefault();
	}

	// Paths without a scheme (classpath:, file:, etc.) are servlet-context-relative and fail for JAR resources.
	private static String resolveCredentialsResourceLocation(String path) {
		if (path.contains(":")) {
			return path;
		}
		return "classpath:" + path;
	}

	@Bean
	public Firestore firestore(FirebaseApp firebaseApp) {
		return FirestoreClient.getFirestore(firebaseApp);
	}
}
