package com.ecommerce.applicationservice.controller;

import com.ecommerce.applicationservice.service.AppUserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/users")
@Slf4j
public class InternalUserController {

    private final AppUserInfoService appUserInfoService;

    public InternalUserController(AppUserInfoService appUserInfoService) {
        this.appUserInfoService = appUserInfoService;
    }

    @PostMapping("/subdomain")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSubdomain(@RequestBody UpdateSubdomainRequest request) {
        log.info("request:"+request);
        appUserInfoService.updateSubdomainByUsername(request.getUsername(), request.getSubdomain());
    }
    @PostMapping("/subdomain/clear")
    public ResponseEntity<Void> clearSubdomain(Authentication auth, @RequestBody ClearSubdomainRequest request) {
        appUserInfoService.clearSubdomain(request.getUsername());
        return ResponseEntity.noContent().build();
    }

    public static class UpdateSubdomainRequest {
        private String username;
        private String subdomain;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getSubdomain() { return subdomain; }
        public void setSubdomain(String subdomain) { this.subdomain = subdomain; }
    }
}