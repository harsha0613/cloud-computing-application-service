package com.ecommerce.applicationservice.service.impl;

import com.ecommerce.applicationservice.dto.AppUserInfoRequest;
import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.ecommerce.applicationservice.dto.EducationItem;
import com.ecommerce.applicationservice.model.*;
import com.ecommerce.applicationservice.repository.AppUserInfoRepository;
import com.ecommerce.applicationservice.service.AppUserInfoService;
import com.ecommerce.applicationservice.service.FileStorageService;
import com.ecommerce.applicationservice.service.GoogleVisionService;
import com.ecommerce.applicationservice.service.OpenAiService;
import com.ecommerce.applicationservice.service.ProfileMetricsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class AppUserInfoServiceImpl implements AppUserInfoService {

    @Autowired
    private FileStorageService fileStorageService; // used by updateResume()

    private final AppUserInfoRepository repository;
    private final GoogleVisionService googleVisionService;
    private final OpenAiService openAiService;
    private final SupabaseFileStorageService supabaseFileStorageService;
    private final ProfileMetricsService profileMetricsService;
    private final ObjectMapper mapper = new ObjectMapper();

    public AppUserInfoServiceImpl(AppUserInfoRepository repository,
                                  GoogleVisionService googleVisionService,
                                  OpenAiService openAiService,
                                  SupabaseFileStorageService supabaseFileStorageService,
                                  ProfileMetricsService profileMetricsService) {
        this.repository = repository;
        this.googleVisionService = googleVisionService;
        this.openAiService = openAiService;
        this.supabaseFileStorageService = supabaseFileStorageService;
        this.profileMetricsService = profileMetricsService;
    }

    // ================= FETCHERS =================

    @Override
    @Transactional(readOnly = true)
    public AppUserInfoResponse getByUsername(String username) {
        var info = repository.findByUsername(username).orElse(null);
        return info == null ? null : toResponse(info);
    }

    @Override
    @Transactional(readOnly = true)
    public AppUserInfoResponse fetchUserInfo(String username) {
        var fetched = repository.findByUsername(username).orElse(null);
        return fetched == null ? null : toResponse(fetched);
    }

    // ================= UPSERT / FULL SAVE =================

    @Override
    @Transactional
    public AppUserInfoResponse upsert(String username, AppUserInfoRequest request) {
        var info = repository.findByUsername(username).orElseGet(AppUserInfo::new);
        info.setUsername(username);
        info.setName(request.getName());
        info.setInterests(request.getInterests());
        info.setGithub(request.getGithub());
        info.setLinkedin(request.getLinkedin());
        info.setLocation(request.getLocation());
        info.setSkills(request.getSkills());
        info.setAbout(request.getAbout());
        info.setEmail(request.getEmail());

        // Education list
        if (request.getEducation() != null) {
            List<EducationEmb> eduList = new ArrayList<>();
            for (EducationItem e : request.getEducation()) {
                EducationEmb emb = new EducationEmb();
                emb.setSchool(e.getSchool());
                emb.setDegree(e.getDegree());
                emb.setFieldOfStudy(e.getFieldOfStudy());
                emb.setGraduationYear(e.getGraduationYear());
                emb.setLocation(e.getLocation());
                eduList.add(emb);
            }
            info.setEducation(eduList);
        }

        // Experiences
        if (request.getExperiences() != null) {
            List<ExperienceEmb> expList = new ArrayList<>();
            for (AppUserInfoRequest.ExperienceItem e : request.getExperiences()) {
                ExperienceEmb em = new ExperienceEmb();
                em.setCompany(e.getCompany());
                em.setRole(e.getRole());
                em.setLocation(e.getLocation());
                em.setStartDate(e.getStartDate());
                em.setEndDate(e.getEndDate());
                em.setCurrent(e.getCurrent());
                em.setDescription(e.getDescription());
                expList.add(em);
            }
            info.setExperiences(expList);
        }

        // Projects
        if (request.getProjects() != null) {
            List<ProjectEmb> projList = new ArrayList<>();
            for (AppUserInfoRequest.ProjectItem p : request.getProjects()) {
                ProjectEmb pm = new ProjectEmb();
                pm.setTitle(p.getTitle());
                pm.setDescription(p.getDescription());
                pm.setTechStackCsv(
                        p.getTechStack() != null && !p.getTechStack().isEmpty()
                                ? String.join(",", p.getTechStack())
                                : null
                );
                pm.setLink(p.getLink());
                pm.setGithub(p.getGithub());
                projList.add(pm);
            }
            info.setProjects(projList);
        }
        if(request.getCertifications()!=null) {
            List<CertificationEmb> cerList = new ArrayList<>();
            for (AppUserInfoRequest.CertificationItem c : request.getCertifications()) {
                CertificationEmb cb = new CertificationEmb();
                cb.setName(c.getName());
                cb.setOrganization(c.getOrganization());
                cb.setIssueDate(c.getIssueDate());
                cb.setExpirationDate(c.getExpirationDate());
                cb.setCredentialId(c.getCredentialId());
                cb.setCredentialUrl(c.getCredentialUrl());
                cerList.add(cb);
            }
            info.setCertifications(cerList);
        }

        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
        return toResponse(info);
    }

    // ================= PARTIAL UPDATES =================

    @Override
    @Transactional
    public void updateAbout(String username, String about) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));
        info.setAbout(about);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    @Override
    @Transactional
    public void updateSkills(String username, List<String> skills) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));
        info.setSkills(skills);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    @Override
    @Transactional
    public void updateEducation(String username, List<AppUserInfoResponse.EducationItem> education) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        List<EducationEmb> eduList = new ArrayList<>();
        for (AppUserInfoResponse.EducationItem e : education) {
            EducationEmb emb = new EducationEmb();
            emb.setSchool(e.getSchool());
            emb.setDegree(e.getDegree());
            emb.setFieldOfStudy(e.getFieldOfStudy());
            emb.setGraduationYear(e.getGraduationYear());
            emb.setLocation(e.getLocation());
            eduList.add(emb);
        }
        info.setEducation(eduList);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    @Override
    @Transactional
    public void updateExperiences(String username, List<AppUserInfoRequest.ExperienceItem> experiences) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        List<ExperienceEmb> list = new ArrayList<>();
        for (AppUserInfoRequest.ExperienceItem e : experiences) {
            ExperienceEmb em = new ExperienceEmb();
            em.setCompany(e.getCompany());
            em.setRole(e.getRole());
            em.setLocation(e.getLocation());
            em.setStartDate(e.getStartDate());
            em.setEndDate(e.getEndDate());
            em.setCurrent(e.getCurrent());
            em.setDescription(e.getDescription());
            list.add(em);
        }
        info.setExperiences(list);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    @Override
    @Transactional
    public void updateProjects(String username, List<AppUserInfoRequest.ProjectItem> projects) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        List<ProjectEmb> list = new ArrayList<>();
        for (AppUserInfoRequest.ProjectItem p : projects) {
            ProjectEmb pm = new ProjectEmb();
            pm.setTitle(p.getTitle());
            pm.setDescription(p.getDescription());
            pm.setTechStackCsv(
                    p.getTechStack() != null && !p.getTechStack().isEmpty()
                            ? String.join(",", p.getTechStack())
                            : null
            );
            pm.setLink(p.getLink());
            pm.setGithub(p.getGithub());
            list.add(pm);
        }
        info.setProjects(list);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    // ================= RESUME META / FILE HANDLING =================

    @Override
    @Transactional
    public void updateResumeMeta(String username, String fileName, String contentType, long size) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        info.setResumeFileName(fileName);
        info.setResumeContentType(contentType);
        info.setResumeSize(size);

        repository.save(info);
        profileMetricsService.trackResumeUpload(info);
    }

    @Override
    @Transactional
    public void updateResume(String username, MultipartFile file) {
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        // Upload new resume (non-supabase path)
        String uploadedUrl = fileStorageService.uploadResume(username, file);

        // Delete old resume if exists
        if (info.getResumeFileName() != null && !info.getResumeFileName().isBlank()) {
            fileStorageService.deleteFile(info.getResumeFileName());
        }

        info.setResumeFileName(uploadedUrl);
        info.setResumeContentType(file.getContentType());
        info.setResumeSize(file.getSize());

        repository.save(info);
        profileMetricsService.trackResumeUpload(info);
    }

    // ================= SUBDOMAIN =================

    @Override
    @Transactional
    public void updateSubdomainByUsername(String username, String subdomain) {
        var user = repository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        user.setSubdomain(subdomain);
        String link = "http://" + subdomain + ".localhost:4000";
        user.setPortfolioUrl(link);

        log.info("setting subdomain: {}", subdomain);
        log.info("setting link: {}", link);

        repository.save(user);
    }

    // ================= AI PARSING FLOW =================

    @Override
    @Transactional
    public AppUserInfoResponse parseAndSaveResume(String username, MultipartFile file) throws Exception {

        // 1️⃣ Upload to Supabase
        String supabaseUrl = supabaseFileStorageService.uploadResume(username, file);

        // 2️⃣ Extract text using Vision
        String resumeText = googleVisionService.extractText(file);
        log.info("resume text for {}: {}", username, resumeText);

// 3️⃣ Parse with OpenAI — now returns JsonNode
        JsonNode parsedNode = openAiService.extractProfileFromResume(resumeText);

// 4️⃣ Convert JSON to DTO
        AppUserInfoRequest parsedRequest = mapper.convertValue(parsedNode, AppUserInfoRequest.class);

        // 4️⃣ Save/update resume metadata (Supabase URL as stored path)
        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));

        // delete old resume if any in Supabase
        if (info.getResumeFileName() != null && !info.getResumeFileName().isBlank()) {
            supabaseFileStorageService.deleteFile(info.getResumeFileName());
        }

        info.setResumeFileName(supabaseUrl);
        info.setResumeContentType(file.getContentType());
        info.setResumeSize(file.getSize());

        repository.save(info);
        profileMetricsService.trackResumeUpload(info);

        // 5️⃣ Convert parsedRequest → response and attach resume URL
        AppUserInfoResponse response = mapper.convertValue(parsedRequest, AppUserInfoResponse.class);
        response.setUsername(username);
        response.setResumeUrl(supabaseUrl);

        return response;
    }

    // ================= RESUME JSON STORAGE =================

    @Override
    @Transactional
    public void saveResumeJson(String username, JsonNode resumeJson) {
        String jsonString = resumeJson != null ? resumeJson.toString() : null;
        log.info("Saving resumeJson for user {} (null? {})", username, jsonString == null);

        var info = repository.findByUsername(username)
                .orElseGet(() -> new AppUserInfo(username));
        info.setResumeJson(jsonString);
        repository.save(info);
        profileMetricsService.trackProfileUpdate(info);
    }

    @Override
    @Transactional(readOnly = true)
    public JsonNode getResumeJson(String username) {
        Optional<AppUserInfo> opt = repository.findByUsername(username);
        if (opt.isEmpty() || opt.get().getResumeJson() == null) {
            return null;
        }
        try {
            return mapper.readTree(opt.get().getResumeJson());
        } catch (Exception e) {
            log.warn("Failed to parse stored resumeJson for user {}: {}", username, e.getMessage());
            return null;
        }
    }

    // ================= MAPPER =================

    private AppUserInfoResponse toResponse(AppUserInfo info) {
        AppUserInfoResponse resp = new AppUserInfoResponse();
        resp.setUsername(info.getUsername());
        resp.setName(info.getName());
        resp.setInterests(info.getInterests());
        resp.setGithub(info.getGithub());
        resp.setLinkedin(info.getLinkedin());
        resp.setLocation(info.getLocation());
        resp.setSkills(info.getSkills());
        resp.setAbout(info.getAbout());
        resp.setSubdomain(info.getSubdomain());
        resp.setResumeFileName(info.getResumeFileName());
        resp.setResumeContentType(info.getResumeContentType());
        resp.setResumeSize(info.getResumeSize());
        resp.setEmail(info.getEmail());

        // Education → DTO list
        if (info.getEducation() != null) {
            List<AppUserInfoResponse.EducationItem> eduItems = new ArrayList<>();
            for (EducationEmb e : info.getEducation()) {
                AppUserInfoResponse.EducationItem item = new AppUserInfoResponse.EducationItem();
                item.setSchool(e.getSchool());
                item.setDegree(e.getDegree());
                item.setFieldOfStudy(e.getFieldOfStudy());
                item.setGraduationYear(e.getGraduationYear());
                item.setLocation(e.getLocation());
                eduItems.add(item);
            }
            resp.setEducation(eduItems);
        }

        // Experiences
        if (info.getExperiences() != null) {
            List<AppUserInfoResponse.ExperienceItem> list = new ArrayList<>();
            for (ExperienceEmb e : info.getExperiences()) {
                AppUserInfoResponse.ExperienceItem item = new AppUserInfoResponse.ExperienceItem();
                item.setCompany(e.getCompany());
                item.setRole(e.getRole());
                item.setLocation(e.getLocation());
                item.setStartDate(e.getStartDate());
                item.setEndDate(e.getEndDate());
                item.setCurrent(e.getCurrent());
                item.setDescription(e.getDescription());
                list.add(item);
            }
            resp.setExperiences(list);
        }

        // Projects
        if (info.getProjects() != null) {
            List<AppUserInfoResponse.ProjectItem> list = new ArrayList<>();
            for (ProjectEmb p : info.getProjects()) {
                AppUserInfoResponse.ProjectItem item = new AppUserInfoResponse.ProjectItem();
                item.setTitle(p.getTitle());
                item.setDescription(p.getDescription());
                item.setTechStack(
                        p.getTechStackCsv() != null && !p.getTechStackCsv().isBlank()
                                ? List.of(p.getTechStackCsv().split(","))
                                .stream().map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .toList()
                                : List.of()
                );
                item.setLink(p.getLink());
                item.setGithub(p.getGithub());
                list.add(item);
            }
            resp.setProjects(list);
        }
        if (info.getCertifications() != null) {
            List<AppUserInfoResponse.CertificationItem> cerList = new ArrayList<>();

            for (CertificationEmb c : info.getCertifications()) {
                AppUserInfoResponse.CertificationItem item = new AppUserInfoResponse.CertificationItem();
                item.setName(c.getName());
                item.setOrganization(c.getOrganization());
                item.setIssueDate(c.getIssueDate());
                item.setExpirationDate(c.getExpirationDate());
                item.setCredentialId(c.getCredentialId());
                item.setCredentialUrl(c.getCredentialUrl());

                cerList.add(item);
            }

            resp.setCertifications(cerList);
        }

        return resp;
    }

    @Transactional
    public void deleteProfileByUsername(String username) {
        var userOpt = repository.findByUsername(username);

        if (userOpt.isEmpty()) {
            log.warn("Profile not found for {}. Skipping delete.", username);
            return; // Do NOT throw inside @Transactional
        }

        var user = userOpt.get();

        // Delete resume from storage
        if (user.getResumeFileName() != null && !user.getResumeFileName().isBlank()) {
            try {
                supabaseFileStorageService.deleteFile(user.getResumeFileName());
            } catch (Exception e) {
                log.warn("Could not delete resume file for {}: {}", username, e.getMessage());
            }
        }

        repository.delete(user);
    }


    @Override
    @Transactional
    public void clearSubdomain(String username) {
        var u = repository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        u.setSubdomain(null);
        u.setPortfolioUrl(null);

        repository.save(u);
    }
}
