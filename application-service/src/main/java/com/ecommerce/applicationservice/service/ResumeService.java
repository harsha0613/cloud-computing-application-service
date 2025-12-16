package com.ecommerce.applicationservice.service;


import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.repository.AppUserInfoRepository;
import com.ecommerce.applicationservice.security.JwtUtil;
import com.ecommerce.applicationservice.tools.PdfResumeGenerator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public class ResumeService {
    private final AppUserInfoRepository userRepo;
    private final JwtUtil jwtUtil;
    private final PdfResumeGenerator pdfGenerator;

    public ResumeService(AppUserInfoRepository userRepo, JwtUtil jwtUtil, PdfResumeGenerator pdfGenerator) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
        this.pdfGenerator = pdfGenerator;
    }

    public byte[] generateUserResume(HttpServletRequest request) throws Exception {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new RuntimeException("Missing token");
        }
        String token = header.substring(7);
        String username = jwtUtil.extractUsername(token);

        AppUserInfo user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return pdfGenerator.createResumePdf(user);
    }
}