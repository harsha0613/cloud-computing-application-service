package com.ecommerce.applicationservice.service.impl;

import com.ecommerce.applicationservice.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupabaseFileStorageService implements FileStorageService {

    private final WebClient webClient;

    @Value("${SUPABASE_URL}")
    private String supabaseUrl;

    @Value("${SUPABASE_SERVICE_KEY}")
    private String supabaseKey;

    @Value("${SUPABASE_BUCKET}")
    private String bucket;

    @Override
    public String uploadResume(String username, MultipartFile file) {
        return upload(username, "resume", file);
    }

    // 🔥 FIX: ADD THIS MISSING PRIVATE METHOD
    private String upload(String username, String folder, MultipartFile file) {
        try {
            String extension = "";
            String original = file.getOriginalFilename();
            if (original != null && original.contains(".")) {
                extension = original.substring(original.lastIndexOf("."));
            }

            String unique = UUID.randomUUID() + extension;
            String objectPath = username + "/" + folder + "/" + unique;

            String uploadUrl = supabaseUrl + "/storage/v1/object/" + bucket + "/" + objectPath;

            webClient.post()
                    .uri(uploadUrl)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("apikey", supabaseKey)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .bodyValue(file.getBytes())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + objectPath;

        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to Supabase", e);
        }
    }

    @Override
    public void deleteFile(String path) {
        if (path == null) return;

        try {
            String prefix = "/storage/v1/object/public/" + bucket + "/";
            int idx = path.indexOf(prefix);
            if (idx == -1) return;

            String objectPath = path.substring(idx + prefix.length());
            String url = supabaseUrl + "/storage/v1/object/" + bucket + "/" + objectPath;

            webClient.delete()
                    .uri(url)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("apikey", supabaseKey)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

        } catch (Exception ignored) {}
    }

    @Override
    public String resolvePublicUrl(String path) {
        return path;
    }
}
