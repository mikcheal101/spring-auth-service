package com.mikkytrionze.auth.infrastructure.database;

import com.mikkytrionze.auth.application.service.UserService;
import com.mikkytrionze.auth.domain.model.ERole;
import com.mikkytrionze.auth.domain.model.Permission;
import com.mikkytrionze.auth.domain.model.Role;
import com.mikkytrionze.auth.domain.model.User;
import com.mikkytrionze.auth.domain.repository.PermissionRepository;
import com.mikkytrionze.auth.domain.repository.RoleRepository;
import com.mikkytrionze.auth.domain.repository.UserRepository;
import com.mikkytrionze.auth.domain.service.PermissionService;
import com.mikkytrionze.auth.domain.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class Seeder {

    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private final PermissionService permissionService;

    @Bean
    CommandLineRunner seedSuperAdmin(UserService userService) {
        return args -> {
            Set<Permission> allPermissions = seedPermissions("church");
            Set<Role> allRoles = seedRoles(allPermissions);

            if (Objects.isNull(userService.findByUsername("super-admin"))) {
                Role superAdminRole = allRoles.stream()
                        .filter(r -> r.getName() == ERole.SUPER_ADMIN)
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("SUPER_ADMIN role not found"));
                superAdminRole.setPermissions(allPermissions);
                roleService.updateObject(superAdminRole);

                User user = User.builder()
                        .username("super-admin")
                        .password(passwordEncoder.encode("super-admin"))
                        .roles(new HashSet<>(Set.of(superAdminRole)))
                        .build();
                userService.saveObject(user);
                log.info("Super admin seed saved!");
            }
        };
    }

    private Set<Role> seedRoles(Set<Permission> allPermissions) {
        return Arrays.stream(ERole.values())
                .map(roleName -> roleService.findByName(roleName)
                        .orElseGet(() -> {
                            Role role = Role.builder()
                                    .name(roleName)
                                    .build();
                            return roleService.saveObject(role);
                        }))
                .collect(Collectors.toSet());
    }

    private Set<Permission> seedPermissions(String resource) {
        Set<String> permissionNames = Set.of(
                "CAN_CREATE", "CAN_READ", "CAN_UPDATE", "CAN_DELETE", "CAN_VIEW");

        return permissionNames.stream()
                .map(name -> permissionService.findByName(name)
                        .orElseGet(() -> {
                            Permission permission = Permission.builder()
                                    .name(String.format("%s_%s", name, resource).toUpperCase())
                                    .build();
                            return permissionService.saveObject(permission);
                        }))
                .collect(Collectors.toSet());
    }
}
