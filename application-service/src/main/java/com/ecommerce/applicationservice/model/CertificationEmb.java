package com.ecommerce.applicationservice.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class CertificationEmb {
    private String name;
    private String organization;
    private String issueDate;
    private String expirationDate;
    private String credentialId;
    private String credentialUrl;
}
