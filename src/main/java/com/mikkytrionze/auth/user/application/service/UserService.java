package com.mikkytrionze.auth.user.application.service;

import com.mikkytrionze.auth.user.domain.model.User;
import com.mikkytrionze.auth.user.domain.repository.UserRepository;
import com.mikkytrionze.auth.user.domain.service.UserLookupService;
import com.mikkytrionze.auth.common.domain.service.SaveAble;
import com.mikkytrionze.auth.roles.domain.model.ERole;
import com.mikkytrionze.auth.roles.domain.service.RoleService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserLookupService, UserDetailsService, SaveAble<User> {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleService roleService;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user with username: {}", username);
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(String.format("User with username: %s not found!", username)));

        Set<GrantedAuthority> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> {
                    String permissionName = permission.getName().trim().toLowerCase();
                    return new SimpleGrantedAuthority(permissionName);
                })
                .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                permissions);
    }

    public User findByUsername(String username) {
        log.info("Finding user with username: {}", username);
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public User saveObject(User user) throws IllegalArgumentException {
        if (Objects.isNull(user)) {
            throw new IllegalArgumentException("User cannot be null!");
        }

        if (Objects.isNull(findByUsername(user.getUsername()))) {
            userRepository.saveAndFlush(user);
        }

        return user;
    }

    public void processMemberCreatedEvent(String username, List<String> roles) {
        log.info("Processing member created event for username: {}", username);
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(username));
        user.setRoles(roles.stream()
                .map(roleName -> roleService.findByName(ERole.valueOf(roleName.toUpperCase()))
                        .orElse(null))
                .collect(Collectors.toSet()));
        saveObject(user);
    }
}
