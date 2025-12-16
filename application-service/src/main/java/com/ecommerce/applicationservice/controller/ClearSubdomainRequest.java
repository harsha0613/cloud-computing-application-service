package com.ecommerce.applicationservice.controller;

import lombok.Data;

@Data
class ClearSubdomainRequest {
    private String username;

    public ClearSubdomainRequest(String username) {
        this.username = username;
    }
}