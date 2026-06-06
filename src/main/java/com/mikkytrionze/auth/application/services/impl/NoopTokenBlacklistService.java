package com.mikkytrionze.auth.application.services.impl;

import com.mikkytrionze.auth.application.services.TokenBlacklistService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NoopTokenBlacklistService implements TokenBlacklistService {

    @Override
    public void blacklist(String jti, long ttlMillis) {
        log.warn("No-op blacklist — token {} would be blacklisted if Redis were configured", jti);
    }

    @Override
    public boolean isBlacklisted(String jti) {
        return false;
    }
}
