package com.ecommerce.applicationservice.service;

import com.ecommerce.applicationservice.dto.PublicUserProfileResponse;

public interface PublicUserProfileService {
    PublicUserProfileResponse getBySubdomain(String subdomain);
}