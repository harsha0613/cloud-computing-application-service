package com.ecommerce.applicationservice.service;

import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class GoogleVisionService {

    public String extractText(MultipartFile file) throws Exception {
        String contentType = file.getContentType();
        if (contentType != null && contentType.equalsIgnoreCase("application/pdf")) {
            return extractFromPdf(file);
        } else {
            return extractFromImage(file);
        }
    }

    // ✅ Extract text from images (JPG, PNG)
    private String extractFromImage(MultipartFile file) throws IOException {
        try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
            ByteString imgBytes = ByteString.readFrom(file.getInputStream());
            Image image = Image.newBuilder().setContent(imgBytes).build();

            Feature feature = Feature.newBuilder()
                    .setType(Feature.Type.DOCUMENT_TEXT_DETECTION)
                    .build();

            AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                    .addFeatures(feature)
                    .setImage(image)
                    .build();

            BatchAnnotateImagesResponse response = vision.batchAnnotateImages(List.of(request));
            AnnotateImageResponse res = response.getResponses(0);

            if (res.hasError()) {
                throw new RuntimeException("Google Vision API Error: " + res.getError().getMessage());
            }

            return res.getFullTextAnnotation().getText();
        }
    }

    // ✅ Extract text from multi-page PDFs
    private String extractFromPdf(MultipartFile file) throws IOException {
        try (ImageAnnotatorClient vision = ImageAnnotatorClient.create()) {
            ByteString content = ByteString.readFrom(file.getInputStream());

            Feature feature = Feature.newBuilder()
                    .setType(Feature.Type.DOCUMENT_TEXT_DETECTION)
                    .build();

            InputConfig inputConfig = InputConfig.newBuilder()
                    .setMimeType("application/pdf")
                    .setContent(content)
                    .build();

            AnnotateFileRequest request = AnnotateFileRequest.newBuilder()
                    .addFeatures(feature)
                    .setInputConfig(inputConfig)
                    .build();

            BatchAnnotateFilesResponse response = vision.batchAnnotateFiles(List.of(request));
            AnnotateFileResponse fileResponse = response.getResponses(0);

            StringBuilder extractedText = new StringBuilder();
            for (AnnotateImageResponse imageResponse : fileResponse.getResponsesList()) {
                if (imageResponse.hasError()) {
                    throw new RuntimeException("Google Vision API Error: " + imageResponse.getError().getMessage());
                }
                extractedText.append(imageResponse.getFullTextAnnotation().getText()).append("\n");
            }
            return extractedText.toString();
        }
    }
}
