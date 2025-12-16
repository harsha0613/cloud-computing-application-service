package com.ecommerce.applicationservice.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadResume(String username, MultipartFile file);
    void deleteFile(String path);
    String resolvePublicUrl(String path);
}