package com.ecommerce.applicationservice.controller;

import com.ecommerce.applicationservice.dto.PublicUserProfileResponse;
import com.ecommerce.applicationservice.service.PublicUserProfileService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/public/profile")
public class PublicUserProfileController {

    private final PublicUserProfileService service;

    public PublicUserProfileController(PublicUserProfileService service) {
        this.service = service;
    }

    @GetMapping
    public PublicUserProfileResponse getPublicProfile(HttpServletRequest request) {

    log.info("request:"+request);
        String sub=extractSubdomain(request);
        log.info("sub:"+sub);
        return service.getBySubdomain(sub);
    }

    public static String extractSubdomain(HttpServletRequest request) {
        // Prefer Origin if available (for local dev)
        String origin = request.getHeader("Origin");
        String host = (origin != null) ? origin : request.getHeader("Host");

        if (host == null) return null;

        host = host.replaceFirst("http?://", ""); // remove scheme
        host = host.split(":")[0]; // remove port
        String[] parts = host.split("\\.");

        if (parts.length < 2) return null; // no subdomain

        String subdomain = parts[0].toLowerCase();
        if (subdomain.equals("localhost") || subdomain.equals("api") || subdomain.equals("www")) {
            return null;
        }

        return subdomain;
    }

    private String extractSubdomain(String host) {
        if (host == null) return null;

        // Remove port if exists
        String hostWithoutPort = host.split(":")[0]; // -> "harsha.localhost"

        // Handle localhost pattern: subdomain.localhost
        if (hostWithoutPort.endsWith("localhost")) {
            String[] parts = hostWithoutPort.split("\\.");
            if (parts.length == 2) { // e.g., "harsha.localhost"
                return parts[0];
            }
        }

        // Handle production pattern: subdomain.domain.com
        String[] parts = hostWithoutPort.split("\\.");
        if (parts.length > 2) {
            return parts[0]; // e.g., "harsha" from "harsha.campusconnect.com"
        }

        return null; // no subdomain found
    }
}
