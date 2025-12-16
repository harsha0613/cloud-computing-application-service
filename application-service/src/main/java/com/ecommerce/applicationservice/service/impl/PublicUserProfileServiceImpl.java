package com.ecommerce.applicationservice.service.impl;

import com.ecommerce.applicationservice.feign.PortfolioClient;
import com.ecommerce.applicationservice.dto.*;
import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.repository.AppUserInfoRepository;
import com.ecommerce.applicationservice.service.PublicUserProfileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PublicUserProfileServiceImpl implements PublicUserProfileService {

    private final AppUserInfoRepository repo;
    private final PortfolioClient portfolioClient;

    public PublicUserProfileServiceImpl(AppUserInfoRepository repo, PortfolioClient portfolioClient) {
        this.repo = repo;
        this.portfolioClient = portfolioClient;
    }

    @Override
    public PublicUserProfileResponse getBySubdomain(String subdomain) {

       String fsubdomain = "http://"+subdomain+".localhost:4000";
       log.info("fsub="+fsubdomain);
        AppUserInfo user = repo.findByPortfolioUrl(fsubdomain)
                .orElseThrow(() -> new RuntimeException("User not found for subdomain: " + fsubdomain));

        PublicPortfolioResponse portfolio = null;
        try {
            portfolio = portfolioClient.getPublicPortfolio(subdomain);
        } catch (Exception e) {
            System.err.println("Portfolio fetch failed for subdomain: " + subdomain + " — " + e.getMessage());
        }
        log.info("user:"+user);
        log.info("portfolio bgUrl:"+portfolio.getBgImageLink());
    log.info("portfolio="+portfolio);
        return PublicUserProfileResponse.builder()
                .name(user.getName())
                .headline(user.getHeadline())
                .location(user.getLocation())
                .website(user.getWebsite())
                .github(user.getGithub())
                .linkedin(user.getLinkedin())
                .twitter(user.getTwitter())
                .about(user.getAbout())
                .skills(user.getSkills())
                .experiences(user.getExperiences())
                .projects(user.getProjects())
                .educations(user.getEducation())
                .certifications(user.getCertifications())
                .resumeUrl(user.getResumeFileName())
                .email(user.getEmail())


                .portfolio(portfolio)
                .build();
    }
}
