package com.mikkytrionze.auth.application.service;

import com.mikkytrionze.auth.domain.model.User;
import com.mikkytrionze.auth.domain.repository.UserRepository;
import com.mikkytrionze.auth.domain.service.SaveAble;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService, SaveAble<User> {

    private final UserRepository userRepository;

    @Override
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
}
