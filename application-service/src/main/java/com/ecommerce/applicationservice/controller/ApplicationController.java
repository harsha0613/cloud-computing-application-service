package com.ecommerce.applicationservice.controller;

import com.ecommerce.applicationservice.dto.AppUserInfoRequest;
import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.ecommerce.applicationservice.dto.UserInfoHomePageResponse;
import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.security.JwtUtil;
import com.ecommerce.applicationservice.service.AppUserInfoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/application")
public class ApplicationController {

    private final AppUserInfoService service;
    private final JwtUtil jwtUtil;
    private final ObjectMapper mapper;

    public ApplicationController(AppUserInfoService service, JwtUtil jwtUtil, ObjectMapper mapper) {
        this.service = service;
        this.jwtUtil = jwtUtil;
        this.mapper = mapper;
    }

    @GetMapping("/me")
    public ResponseEntity<AppUserInfoResponse> getMyProfile(Authentication auth) {
        String username = auth.getName();
        AppUserInfoResponse response = service.getByUsername(username);
        if (response == null) return ResponseEntity.ok().build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me")
    public ResponseEntity<Void> patchMe(@Valid @RequestBody AppUserInfoRequest payload, Authentication auth) {
        service.upsert(auth.getName(), payload);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/me/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> uploadResume(@RequestParam("file") MultipartFile file, Authentication auth) {
        try {
            service.updateResume(auth.getName(), file);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PatchMapping("/me/about")
    public ResponseEntity<Void> patchAbout(@RequestBody String about, Authentication auth) {
        service.updateAbout(auth.getName(), about);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/skills")
    public ResponseEntity<Void> patchSkills(@RequestBody java.util.List<String> skills, Authentication auth) {
        service.updateSkills(auth.getName(), skills);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/experiences")
    public ResponseEntity<Void> patchExperiences(@RequestBody java.util.List<AppUserInfoRequest.ExperienceItem> experiences, Authentication auth) {
        service.updateExperiences(auth.getName(), experiences);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/projects")
    public ResponseEntity<Void> patchProjects(@RequestBody java.util.List<AppUserInfoRequest.ProjectItem> projects, Authentication auth) {
        service.updateProjects(auth.getName(), projects);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/me/resume/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AppUserInfoResponse> parseResume(
            @RequestParam("file") MultipartFile file,
            Authentication auth) {
        String username = auth.getName();
        try {
            AppUserInfoResponse response = service.parseAndSaveResume(username, file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Resume parsing failed for {}: {}", username, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    //

    @PutMapping("/me/resume-json")
    public ResponseEntity<Void> saveResumeJson(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> body
    ) {
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(token);

        JsonNode resumeJson = mapper.valueToTree(body.get("resumeJson"));
        service.saveResumeJson(username, resumeJson);

        return ResponseEntity.ok().build();
    }
    @GetMapping("/me/resume-json")
    public ResponseEntity<JsonNode> getMyResumeJson( @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String username = jwtUtil.extractUsername(token);
        JsonNode resumeJson = service.getResumeJson(username);

        if (resumeJson == null || resumeJson.isNull()) {
            return ResponseEntity.noContent().build(); // 204 if no resume yet
        }

        return ResponseEntity.ok(resumeJson);
    }
    @Transactional
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteProfile(Authentication auth) {
        String username = auth.getName();

        try {
            service.deleteProfileByUsername(username);
            return ResponseEntity.noContent().build();  // 204 No Content
        } catch (Exception e) {
            log.error("Failed to delete profile for {}: {}", username, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


}




