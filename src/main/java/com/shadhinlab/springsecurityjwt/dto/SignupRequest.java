package com.shadhinlab.springsecurityjwt.dto;

import com.shadhinlab.springsecurityjwt.entity.Role;

public record SignupRequest(String email, String password, String firstName, String lastName, Role role) { }
