package com.portfolio.service;

import com.portfolio.exception.FileUploadException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Service
public class SupaBaseStorageService {

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String supabaseServiceKey;
    private final String bucket;

    public SupaBaseStorageService(
            @Value("${supabase.url}") String supabaseUrl,
            @Value("${supabase.service-key}") String supabaseServiceKey,
            @Value("${supabase.bucket:portfolio-images}") String bucket) {

        this.supabaseUrl = supabaseUrl;
        this.supabaseServiceKey = supabaseServiceKey;
        this.bucket = bucket;

        this.restClient = RestClient.builder()
                .baseUrl(supabaseUrl)
                .build();
    }

    public String upload(
            byte[] fileBytes,
            String fileName,
            String contentType,
            String folder) {

        try {
            String extension = "";

            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = fileName.substring(dotIndex);
            }

            String uniqueFileName =
                    UUID.randomUUID() + extension;

            String objectPath = folder + "/" + uniqueFileName;

            ResponseEntity<String> response = restClient.post()
                    .uri("/storage/v1/object/{bucket}/{path}",
                            bucket,
                            objectPath)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + supabaseServiceKey
                    )
                    .header(
                            "apikey",
                            supabaseServiceKey
                    )
                    .header(
                            HttpHeaders.CONTENT_TYPE,
                            contentType
                    )
                    .body(fileBytes)
                    .retrieve()
                    .toEntity(String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new FileUploadException(
                        "Supabase upload failed: " + response.getBody()
                );
            }

            return supabaseUrl
                    + "/storage/v1/object/public/"
                    + bucket
                    + "/"
                    + objectPath;

        } catch (Exception e) {

            if (e instanceof FileUploadException) {
                throw (FileUploadException) e;
            }

            throw new FileUploadException(
                    "Could not upload file to Supabase.",
                    e
            );
        }
    }

    public void delete(String fileUrl) {

        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }

        try {

            String publicPrefix =
                    supabaseUrl
                            + "/storage/v1/object/public/"
                            + bucket
                            + "/";

            if (!fileUrl.startsWith(publicPrefix)) {
                return;
            }

            String objectPath =
                    fileUrl.substring(publicPrefix.length());

            restClient.delete()
                    .uri("/storage/v1/object/{bucket}/{path}",
                            bucket,
                            objectPath)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + supabaseServiceKey
                    )
                    .header(
                            "apikey",
                            supabaseServiceKey
                    )
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {

            throw new FileUploadException(
                    "Could not delete file from Supabase.",
                    e
            );
        }
    }
}