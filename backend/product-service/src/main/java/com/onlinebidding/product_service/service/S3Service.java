package com.onlinebidding.product_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import java.io.IOException;
import java.util.UUID;

import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class S3Service {
	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	@Value("${s3.bucket}")
	private String bucket;
	@Value("${s3.base-path}")
	private String basePath;
	@Value("${aws.region}")
	private String region;

	public String uploadFile(MultipartFile file, Long productId) {
		String originalName = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
		String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
		String normalizedBase = basePath == null ? "products" : basePath.replaceAll("^/+|/+$", "");
		String key = String.format("%s/%d/%s-%s", normalizedBase, productId, UUID.randomUUID(), safeName);
		try {
			PutObjectRequest request = PutObjectRequest.builder().bucket(bucket).key(key)
					.contentType(file.getContentType()).build();
			s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
			return String.format("https://%s.s3.%s.amazonaws.com/%s", bucket, region, key);
		} catch (IOException e) {
			throw new RuntimeException("Failed to upload file to S3", e);
		} catch (RuntimeException e) {
			throw new RuntimeException("Failed to upload file to S3: " + e.getMessage(), e);
		}
	}

	public String generatePresignedUrl(String storedUrl) {
		if (storedUrl == null || storedUrl.trim().isEmpty()) {
			return null;
		}
		
		// If storedUrl is already a presigned URL, return it
		if (storedUrl.contains("Signature=")) {
			return storedUrl;
		}

		// Find the key from the stored URL.
		// Expected format: https://bucket.s3.region.amazonaws.com/key
		String prefix = String.format("https://%s.s3.%s.amazonaws.com/", bucket, region);
		String key;
		if (storedUrl.startsWith(prefix)) {
			key = storedUrl.substring(prefix.length());
		} else {
			// fallback if format differs slightly (e.g. s3.amazonaws.com/bucket/key)
			int s3Index = storedUrl.indexOf(".amazonaws.com/");
			if (s3Index != -1) {
				String pathAndKey = storedUrl.substring(s3Index + ".amazonaws.com/".length());
				if (pathAndKey.startsWith(bucket + "/")) {
					key = pathAndKey.substring((bucket + "/").length());
				} else {
					key = pathAndKey;
				}
			} else {
				// If storedUrl doesn't look like an S3 URL, treat it as the key itself
				key = storedUrl;
			}
		}

		try {
			GetObjectRequest getObjectRequest = GetObjectRequest.builder()
					.bucket(bucket)
					.key(key)
					.build();

			GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
					.signatureDuration(Duration.ofMinutes(15))
					.getObjectRequest(getObjectRequest)
					.build();

			PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
			return presignedRequest.url().toString();
		} catch (Exception e) {
			// Log and fallback to returning stored URL if pre-signing fails
			return storedUrl;
		}
	}
}