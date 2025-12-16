package com.ecommerce.applicationservice;

import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import java.io.IOException;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.ecommerce.applicationservice.feign")
public class ApplicationServiceApplication {

    public static void main(String[] args) throws IOException {
        SpringApplication.run(ApplicationServiceApplication.class, args);
        GoogleCredentials credentials = GoogleCredentials.getApplicationDefault();
        System.out.println("Loaded credentials for: " + credentials);

    }
}


