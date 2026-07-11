package com.mikkytrionze.auth.application.service;

import com.mikkytrionze.auth.domain.model.ERole;
import com.mikkytrionze.auth.domain.model.Role;
import com.mikkytrionze.auth.domain.repository.RoleRepository;
import com.mikkytrionze.auth.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role saveObject(Role role) throws IllegalArgumentException {
        if (Objects.isNull(role)) {
            throw new IllegalArgumentException("Role cannot be null!");
        }

        // check if the object exists with similar name
        Optional<Role> searchedRole = roleRepository.findByName(role.getName());

        if (searchedRole.isPresent()) {
            log.info("Role with name: {} already exist!", role.getName());
            return searchedRole.get();
        }

        log.info("Created a new role by name: {}", role.getName());
        return roleRepository.saveAndFlush(role);
    }

    @Override
    public Role updateObject(Role role) {
        if (Objects.isNull(role)) {
            throw new IllegalArgumentException("Role cannot be null!");
        }

        // check if the object exists with similar name
        Optional<Role> searchedRole = roleRepository.findByName(role.getName());

        if (searchedRole.isPresent()) {
            return roleRepository.save(role);
        }

        return role;
    }

    @Override
    public Optional<Role> findByName(ERole role) {
        return roleRepository.findByName(role);
    }
}
