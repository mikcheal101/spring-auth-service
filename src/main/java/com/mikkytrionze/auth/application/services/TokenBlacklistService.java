package com.mikkytrionze.auth.application.services;

public interface TokenBlacklistService {
    void blacklist(String jti, long ttlMillis);
    boolean isBlacklisted(String jti);
}
