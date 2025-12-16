package com.ecommerce.applicationservice.controller;


import com.ecommerce.applicationservice.dto.AppUserInfoResponse;
import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.service.AppUserInfoService;
import com.ecommerce.applicationservice.service.ResumeService;
import com.ecommerce.applicationservice.tools.PdfResumeGenerator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final ResumeService resumeService;
    private final AppUserInfoService userService;
    private final PdfResumeGenerator pdfResumeGenerator;

    public ResumeController(ResumeService resumeService, AppUserInfoService userService, PdfResumeGenerator pdfResumeGenerator) {

        this.resumeService = resumeService;
        this.userService = userService;
        this.pdfResumeGenerator = pdfResumeGenerator;
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generatePdf(@RequestBody AppUserInfo userJson) {
        try {
            byte[] pdf = pdfResumeGenerator.createResumePdf(userJson);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=resume.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }
    @GetMapping(value = "/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadResume(HttpServletRequest request) throws Exception {
        byte[] pdf = resumeService.generateUserResume(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "resume.pdf");
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}