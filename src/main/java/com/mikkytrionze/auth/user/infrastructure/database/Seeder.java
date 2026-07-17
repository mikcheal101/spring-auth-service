package com.mikkytrionze.auth.user.infrastructure.database;

import com.mikkytrionze.auth.roles.domain.service.RoleService;
import com.mikkytrionze.auth.user.application.service.UserService;
import com.mikkytrionze.auth.roles.domain.model.ERole;
import com.mikkytrionze.auth.roles.domain.model.Permission;
import com.mikkytrionze.auth.roles.domain.model.Role;
import com.mikkytrionze.auth.user.domain.model.User;
import com.mikkytrionze.auth.roles.domain.repository.RoleRepository;
import com.mikkytrionze.auth.roles.domain.service.PermissionService;
import com.mikkytrionze.auth.user.domain.service.UserLookupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class Seeder {

    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private final PermissionService permissionService;
    private final RoleRepository roleRepository;

    private static final String ADMIN_CRED = "super-admin";

    @Bean
    CommandLineRunner seedSuperAdmin(UserService userService, UserLookupService userLookupService) {
        return args -> {

            Set<Permission> allPermissions = List.of(
                    "church",
                    "settings",
                    "pastors",
                    "elders",
                    "members",
                    "deacons",
                    "projects",
                    "notifications",
                    "roles",
                    "permissions")
                    .stream()
                    .flatMap(resource -> seedPermissions(resource).stream())
                    .collect(Collectors.toSet());

            List<String> nonSuperAdminPermissions = List.of(
                    "projects",
                    "notifications");
            Set<Permission> wantedPermissions = allPermissions.stream()
                    .filter(permission -> nonSuperAdminPermissions.stream()
                            .noneMatch(resource -> permission.getName().toLowerCase().contains(resource)))
                    .collect(Collectors.toSet());

            seedRoles(null);

            if (Objects.isNull(userLookupService.findByUsername(ADMIN_CRED))) {
                Role superAdminRole = roleRepository.findByName(ERole.SUPER_ADMIN)
                        .orElseThrow(() -> new RuntimeException("SUPER_ADMIN role not found"));
                superAdminRole.setPermissions(wantedPermissions);
                roleRepository.save(superAdminRole);

                User user = User.builder()
                        .username(ADMIN_CRED)
                        .password(passwordEncoder.encode(ADMIN_CRED))
                        .roles(new HashSet<>(Set.of(superAdminRole)))
                        .build();
                userService.saveObject(user);
                log.info("Super admin seed saved!");
            }
        };
    }

    private Set<Role> seedRoles(Set<Permission> permissions) {
        return Arrays.stream(ERole.values())
                .map(roleName -> roleService.findByName(roleName)
                        .orElseGet(() -> {
                            Role role = Role.builder()
                                    .name(roleName)
                                    .permissions(permissions)
                                    .createdAt(Instant.now())
                                    .createdBy(ADMIN_CRED)
                                    .build();
                            return roleService.saveObject(role);
                        }))
                .collect(Collectors.toSet());
    }

    private Set<Permission> seedPermissions(String resource) {
        Set<String> permissionNames = Set.of(
                "CAN_CREATE", "CAN_READ", "CAN_UPDATE", "CAN_DELETE", "CAN_VIEW");

        return permissionNames.stream()
                .map(name -> {
                    String fullName = String.format("%s_%s", name, resource).toUpperCase();
                    return permissionService.findByName(fullName)
                            .orElseGet(() -> {
                                Permission permission = Permission.builder()
                                        .name(fullName)
                                        .createdAt(Instant.now())
                                        .createdBy(ADMIN_CRED)
                                        .build();
                                return permissionService.saveObject(permission);
                            });
                })
                .collect(Collectors.toSet());
    }
}
