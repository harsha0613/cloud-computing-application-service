package com.ecommerce.applicationservice.tools;

import com.ecommerce.applicationservice.model.AppUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PdfResumeGenerator {

    public byte[] createResumePdf(AppUserInfo user) throws Exception {
        log.info("user:"+user);
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

        // HEADER
        // ======= HEADER =======
        if (notEmpty(user.getName())) {
            Paragraph namePara = new Paragraph(user.getName(), nameFont);
            namePara.setAlignment(Element.ALIGN_CENTER);
            doc.add(namePara);
        }

        Paragraph contactPara = new Paragraph();
        contactPara.setAlignment(Element.ALIGN_CENTER);
        if (notEmpty(user.getLocation())) {
            contactPara.add(new Chunk(user.getLocation(), normalFont));
        }
// Normal text (email, phone)
        if (notEmpty(user.getEmail())) {
            contactPara.add(new Chunk(user.getEmail(), normalFont));
        }

        if (notEmpty(user.getPhone())) {
            if (notEmpty(user.getEmail())) contactPara.add(new Chunk(" | ", normalFont));
            contactPara.add(new Chunk(user.getPhone(), normalFont));
        }

// LinkedIn (Blue + Clickable)
        if (notEmpty(user.getLinkedin())) {
            Chunk separator = new Chunk(" | ", normalFont);
            contactPara.add(separator);

            Chunk linkedIn = new Chunk("LinkedIn", new Font(Font.HELVETICA, 11, Font.UNDERLINE, new java.awt.Color(0, 0, 255)));
            linkedIn.setAnchor(user.getLinkedin());
            contactPara.add(linkedIn);
        }

// GitHub (Blue + Clickable)
        if (notEmpty(user.getGithub())) {
            Chunk separator = new Chunk(" | ", normalFont);
            contactPara.add(separator);

            Chunk github = new Chunk("GitHub", new Font(Font.HELVETICA, 11, Font.UNDERLINE, new java.awt.Color(0, 0, 255)));
            github.setAnchor(user.getGithub());
            contactPara.add(github);
        }

        doc.add(contactPara);
        doc.add(Chunk.NEWLINE);


        // Socials
//        String socials = join(user.getLinkedin(), user.getGithub());
//        if (notEmpty(socials))
//            doc.add(new Paragraph(socials, normalFont));
//
//        doc.add(Chunk.NEWLINE);

        // EXPERIENCE
        if (user.getExperiences() != null && !user.getExperiences().isEmpty()) {
            doc.add(new Paragraph("Experience", sectionFont));

            for (var exp : user.getExperiences()) {

                String title = join(exp.getRole(), safe(exp.getCompany()));
                if (notEmpty(title))
                    doc.add(new Paragraph(title, normalFont));

                if (notEmpty(exp.getStartDate()) && notEmpty(exp.getEndDate()))
                    doc.add(new Paragraph(exp.getStartDate()+ " - "+exp.getEndDate(), normalFont));




            if(notEmpty(exp.getStartDate()) && !notEmpty(exp.getEndDate())){
                    doc.add(new Paragraph(exp.getStartDate()+"(Present)", normalFont));
                }
                addBulletPoints(doc, exp.getDescription(), normalFont);
                doc.add(Chunk.NEWLINE);
            }
        }

        // PROJECTS
        if (user.getProjects() != null && !user.getProjects().isEmpty()) {
            doc.add(new Paragraph("Projects", sectionFont));

            for (var proj : user.getProjects()) {
                if (notEmpty(proj.getTitle()))
                    doc.add(new Paragraph(proj.getTitle(), normalFont));

                addBulletPoints(doc, proj.getDescription(), normalFont);
                doc.add(Chunk.NEWLINE);
            }
        }

        doc.add(Chunk.NEWLINE);

        // SKILLS
        if (user.getSkills() != null && !user.getSkills().isEmpty()) {
            doc.add(new Paragraph("Skills", sectionFont));
            doc.add(new Paragraph(String.join(", ", user.getSkills()), normalFont));
            doc.add(Chunk.NEWLINE);
        }
        user.getEducation().stream()
                .sorted((a, b) -> safe(b.getGraduationYear()).compareTo(safe(a.getGraduationYear())));
        // EDUCATION
        if (user.getEducation() != null && !user.getEducation().isEmpty()) {
            doc.add(new Paragraph("Education", sectionFont));

            for (var edu : user.getEducation()) {

                // School + Degree + Field
                String title = join(
                        edu.getDegree(),
                        edu.getFieldOfStudy(),
                        edu.getSchool()
                );
                if (notEmpty(title))
                    doc.add(new Paragraph(title, normalFont));

                // Location
                if (notEmpty(edu.getLocation()))
                    doc.add(new Paragraph(edu.getLocation(), normalFont));

                // Graduation Year
                if (notEmpty(edu.getGraduationYear()))
                    doc.add(new Paragraph("Graduation: " + edu.getGraduationYear(), normalFont));

                doc.add(Chunk.NEWLINE);
            }
        }

        doc.close();
        return out.toByteArray();
    }

    // ========== HELPERS ==========

    private void addBulletPoints(Document doc, String text, Font font) throws Exception {
        if (!notEmpty(text)) return;

        String[] points = text.split("~p");
        for (String p : points) {
            if (notEmpty(p)) {
                doc.add(new Paragraph("• " + p.trim(), font));
            }
        }
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty() && !"null".equalsIgnoreCase(s.trim());
    }

    private String safe(String s) {
        return notEmpty(s) ? s : "";
    }

    private String join(String... values) {
        return Arrays.stream(values)
                .filter(this::notEmpty)
                .collect(Collectors.joining(" | "));
    }
}
