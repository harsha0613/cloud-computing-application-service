package com.ecommerce.applicationservice.feign;

import com.ecommerce.applicationservice.dto.PublicPortfolioResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "portfolio-service", url = "http://localhost:8082")
public interface PortfolioClient {

    @GetMapping("/public/portfolio/{subdomain}")
    PublicPortfolioResponse getPublicPortfolio(@PathVariable("subdomain") String subdomain);
}