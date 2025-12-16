package com.ecommerce.applicationservice.service;

import com.ecommerce.applicationservice.dto.AppUserInfoRequest;
import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AppUserInfoService {

    // ===== FETCHERS =====
    AppUserInfoResponse getByUsername(String username);
    AppUserInfoResponse fetchUserInfo(String username);
    JsonNode getResumeJson(String username);


    // ===== UPSERT / FULL SAVE =====
    @Transactional
    AppUserInfoResponse upsert(String username, AppUserInfoRequest request);


    // ===== PARTIAL UPDATES =====
    @Transactional
    void updateAbout(String username, String about);

    @Transactional
    void updateSkills(String username, List<String> skills);

    @Transactional
    void updateEducation(String username, List<AppUserInfoResponse.EducationItem> education);

    @Transactional
    void updateExperiences(String username, List<AppUserInfoRequest.ExperienceItem> experiences);

    @Transactional
    void updateProjects(String username, List<AppUserInfoRequest.ProjectItem> projects);


    // ===== SUBDOMAIN =====
    @Transactional
    void updateSubdomainByUsername(String username, String subdomain);


    // ===== RESUME META / FILE HANDLING =====
    @Transactional
    void updateResumeMeta(String username, String fileName, String contentType, long size);

    @Transactional
    void updateResume(String username, MultipartFile file);


    // ===== RESUME JSON STORAGE =====
    @Transactional
    void saveResumeJson(String username, JsonNode resumeJson);


    // ===== AI PARSING FLOW =====
    @Transactional
    AppUserInfoResponse parseAndSaveResume(String username, MultipartFile file) throws Exception;

    void deleteProfileByUsername(String username);

    void clearSubdomain(String username);
}
