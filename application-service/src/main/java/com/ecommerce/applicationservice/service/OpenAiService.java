package com.ecommerce.applicationservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

@Slf4j
@Service
public class OpenAiService {

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    @Value("${openai.api.key}")
    private String openAiApiKey;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode extractProfileFromResume(String resumeText) throws Exception {

        // ✅ Strong system prompt aligned to your new structure
        String systemPrompt = """
           You are an expert resume parser.
                     Extract structured JSON from raw OCR resume text.
                     Output ONLY valid JSON — no explanations, no markdown, no code blocks.
                
                     GENERAL RULES:
                     - Never fabricate details.
                     - If a field is missing: use "" for strings or [] for arrays.
                     - Preserve the original wording of bullet points, but sanitize bullet formatting.
                     - Generate a short "about" section (max 100 words) written in the user’s tone.
                
                     BULLET-POINT SANITIZATION RULES (STRICT):
                     - All bullet points MUST begin with "~p " only.
                     - Remove ALL existing bullet symbols entirely: "-", "•", "*", "—", "->", "→", ">>", "·", any emoji bullets.
                     - Remove repeated or double bullets (e.g., "--", "- -", "• -", "* -", etc.).
                     - If a line starts with ANY bullet symbol followed by text, convert it to: "~p {text}".
                     - Do NOT produce "~p -", "~p •", "~p --", "~p -{", "~p :".
                     - Final bullet must be plain: "~p " + clean text only.
                     - No nested bullets. Flatten them.
                
                     OUTPUT JSON STRUCTURE (STRICT):
                     {
                       "name": "",
                       "email": "",
                       "phone": "",
                       "about": "",
                       "linkedin": "",
                       "location": "",
                       "education": [
                         {"school": "", "degree": "", "fieldOfStudy": "", "graduationYear": "", "location": ""}
                       ],
                       "experiences": [
                         {"role": "", "company": "", "location": "", "startDate": "", "endDate": "", "current": false, "description": ""}
                       ],
                       "projects": [
                         {"title": "", "description": "", "techStack": [], "github": "", "link": ""}
                       ],
                       "certifications": [
                         {"name": "", "organization": "", "issueDate": "", "expirationDate": "", "credentialId": "", "credentialUrl": ""}
                       ],
                       "skills": []
                     }
                
                     ADDITIONAL DATA CLEANING:
                     - Trim whitespace, newline artifacts, and avoid multi-line fragments inside fields.
                     - Do not wrap values in code formatting.
                     - Return clean JSON only.
                
        """;

        // ✅ User input
        String userPrompt = "Resume text:\n" + resumeText;

        // ✅ Build request body with response_format + max_tokens
        var payload = mapper.createObjectNode();
        payload.put("model", "gpt-4.1-mini");
        payload.put("max_tokens", 3500);

        var messages = mapper.createArrayNode();
        messages.add(mapper.createObjectNode()
                .put("role", "system")
                .put("content", systemPrompt));
        messages.add(mapper.createObjectNode()
                .put("role", "user")
                .put("content", userPrompt));

        payload.set("messages", messages);
        payload.putObject("response_format").put("type", "json_object");

        String requestBody = mapper.writeValueAsString(payload);

        Request request = new Request.Builder()
                .url(OPENAI_URL)
                .header("Authorization", "Bearer " + openAiApiKey)
                .post(RequestBody.create(requestBody, JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {

            String body = response.body().string();
            log.info("OpenAI response: {}", body);

            if (!response.isSuccessful()) {
                throw new RuntimeException("OpenAI API error: " + body);
            }

            JsonNode root = mapper.readTree(body);
            JsonNode choices = root.path("choices");

            if (!choices.isArray() || choices.size() == 0) {
                throw new RuntimeException("OpenAI returned no choices: " + body);
            }

            JsonNode contentNode = choices.get(0).path("message").path("content");

            if (contentNode.isMissingNode()) {
                throw new RuntimeException("Invalid OpenAI response: " + body);
            }

            // ✅ Return formatted JSON
            return mapper.readTree(contentNode.asText());
        }
    }
}
