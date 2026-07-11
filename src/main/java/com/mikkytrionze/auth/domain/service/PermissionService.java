package com.mikkytrionze.auth.domain.service;

import com.mikkytrionze.auth.domain.model.Permission;

import java.util.Optional;

public interface PermissionService extends SaveAble<Permission> {
    Optional<Permission> findByName(String name);
}
