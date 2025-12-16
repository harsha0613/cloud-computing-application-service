package com.ecommerce.applicationservice.controller;

import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.service.AppUserInfoService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class ResumeClientController {
    @Autowired
    AppUserInfoService userService;
    @GetMapping("/api/resume/data")
    public AppUserInfoResponse getResumeData(Authentication auth) {
        return userService.getByUsername(auth.getName());
    }


}
