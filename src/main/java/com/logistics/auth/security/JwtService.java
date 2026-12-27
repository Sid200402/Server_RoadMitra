package com.logistics.auth.security;

import io.jsonwebtoken.Claims;

import java.util.List;
import java.util.UUID;

public interface JwtService {
    String generateAccessToken(UUID userId, List<String> roles);
    Claims parseToken(String token);
}
