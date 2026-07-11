package com.example.cab_app_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserPublicResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
}