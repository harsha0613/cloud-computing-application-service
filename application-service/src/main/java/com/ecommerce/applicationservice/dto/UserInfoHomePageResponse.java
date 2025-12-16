package com.ecommerce.applicationservice.dto;

import lombok.Data;

@Data

public class UserInfoHomePageResponse {
    private String username;
    private Boolean info;
    private Boolean subDomain;
    private Boolean resume;

}
