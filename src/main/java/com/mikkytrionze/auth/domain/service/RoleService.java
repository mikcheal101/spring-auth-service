package com.mikkytrionze.auth.domain.service;

import com.mikkytrionze.auth.domain.model.ERole;
import com.mikkytrionze.auth.domain.model.Role;

import java.util.Optional;

// Manages the Role model.
public interface RoleService extends SaveAble<Role>, UpdateAble<Role> {
    Optional<Role> findByName(ERole name);
}
