package com.ecommerce.applicationservice.dto;

import com.ecommerce.applicationservice.dto.AppUserInfoRequest;
import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.ecommerce.applicationservice.model.*;

import java.util.List;
import java.util.stream.Collectors;

public class AppUserInfoMapper {

    public static AppUserInfoResponse toResponse(AppUserInfo entity) {
        AppUserInfoResponse dto = new AppUserInfoResponse();
        dto.setUsername(entity.getUsername());
        dto.setName(entity.getName());
        dto.setInterests(entity.getInterests());
        dto.setGithub(entity.getGithub());
        dto.setLinkedin(entity.getLinkedin());
        dto.setLocation(entity.getLocation());
        dto.setAbout(entity.getAbout());
        dto.setSkills(entity.getSkills());
        dto.setResumeFileName(entity.getResumeFileName());
        dto.setResumeContentType(entity.getResumeContentType());
        dto.setResumeSize(entity.getResumeSize());
        dto.setSubdomain(entity.getSubdomain());
        dto.setResumeUrl(entity.getResumeFileName());

        // ✅ EDUCATION mapping
        dto.setEducation(entity.getEducation().stream().map(e -> {
            AppUserInfoResponse.EducationItem item = new AppUserInfoResponse.EducationItem();
            item.setSchool(e.getSchool());
            item.setDegree(e.getDegree());
            item.setFieldOfStudy(e.getFieldOfStudy());
            item.setGraduationYear(e.getGraduationYear());
            item.setLocation(e.getLocation());
            return item;
        }).collect(Collectors.toList()));

        // ✅ EXPERIENCE mapping
        dto.setExperiences(entity.getExperiences().stream().map(e -> {
            AppUserInfoResponse.ExperienceItem item = new AppUserInfoResponse.ExperienceItem();
            item.setCompany(e.getCompany());
            item.setRole(e.getRole());
            item.setLocation(e.getLocation());
            item.setStartDate(e.getStartDate());
            item.setEndDate(e.getEndDate());
            item.setCurrent(e.getCurrent());
            item.setDescription(e.getDescription());
            return item;
        }).collect(Collectors.toList()));

        // ✅ PROJECT mapping
        dto.setProjects(entity.getProjects().stream().map(p -> {
            AppUserInfoResponse.ProjectItem item = new AppUserInfoResponse.ProjectItem();
            item.setTitle(p.getTitle());
            item.setDescription(p.getDescription());
            item.setTechStack(List.of(p.getTechStackCsv().split(",")));
            item.setLink(p.getLink());
            item.setGithub(p.getGithub());
            return item;
        }).collect(Collectors.toList()));

        dto.setCertifications(entity.getCertifications().stream().map(p->{
            AppUserInfoResponse.CertificationItem item = new AppUserInfoResponse.CertificationItem();
            item.setName(p.getName());
            item.setOrganization(p.getOrganization());
            item.setIssueDate(p.getIssueDate());
            item.setExpirationDate(p.getExpirationDate());
            item.setCredentialId(p.getCredentialId());
            item.setCredentialUrl(p.getCredentialUrl());
            return item;
        }).collect(Collectors.toList()));

        return dto;
    }

    public static void updateEntity(AppUserInfo entity, AppUserInfoRequest dto) {
        entity.setName(dto.getName());
        entity.setInterests(dto.getInterests());
        entity.setGithub(dto.getGithub());
        entity.setLinkedin(dto.getLinkedin());
        entity.setLocation(dto.getLocation());
        entity.setAbout(dto.getAbout());
        entity.setSkills(dto.getSkills());

        // ✅ EDUCATION update mapping
        entity.setEducation(dto.getEducation().stream().map(e -> {
            EducationEmb emb = new EducationEmb();
            emb.setSchool(e.getSchool());
            emb.setDegree(e.getDegree());
            emb.setFieldOfStudy(e.getFieldOfStudy());
            emb.setGraduationYear(e.getGraduationYear());
            emb.setLocation(e.getLocation());
            return emb;
        }).collect(Collectors.toList()));

        // ✅ EXPERIENCE update mapping
        entity.setExperiences(dto.getExperiences().stream().map(e -> {
            ExperienceEmb emb = new ExperienceEmb();
            emb.setCompany(e.getCompany());
            emb.setRole(e.getRole());
            emb.setLocation(e.getLocation());
            emb.setStartDate(e.getStartDate());
            emb.setEndDate(e.getEndDate());
            emb.setCurrent(e.getCurrent());
            emb.setDescription(e.getDescription());
            return emb;
        }).collect(Collectors.toList()));

        // ✅ PROJECT update mapping
        entity.setProjects(dto.getProjects().stream().map(p -> {
            ProjectEmb emb = new ProjectEmb();
            emb.setTitle(p.getTitle());
            emb.setDescription(p.getDescription());
            emb.setTechStackCsv(String.join(",", p.getTechStack() != null ? p.getTechStack() : List.of()));
            emb.setLink(p.getLink());
            emb.setGithub(p.getGithub());
            return emb;
        }).collect(Collectors.toList()));

        entity.setCertifications(dto.getCertifications().stream().map(p->{
            CertificationEmb emb = new CertificationEmb();
            emb.setName(p.getName());
            emb.setOrganization(p.getOrganization());
            emb.setIssueDate(p.getIssueDate());
            emb.setExpirationDate(p.getExpirationDate());
            emb.setCredentialId(p.getCredentialId());
            emb.setCredentialUrl(p.getCredentialUrl());
            return emb;
        }).collect(Collectors.toList()));
    }
}
