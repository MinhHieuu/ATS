package com.example.ats.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
public class User {
    private Long id;
    private String email;
    private String fullname;
    private String password;
    private String phone;
    private String avatarUrl;
    private Boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    private Role role;
    private Boolean emailVerified;
}
