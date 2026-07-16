package com.mikkytrionze.auth.user.domain.service;

import org.springframework.security.core.userdetails.UserDetails;

public interface UserLookupService {
    UserDetails loadUserByUsername(String username);
}
