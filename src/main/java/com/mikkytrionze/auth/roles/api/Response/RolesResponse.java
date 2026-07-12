package com.mikkytrionze.auth.roles.api.Response;

import org.jspecify.annotations.NonNull;

public record RolesResponse(
        @NonNull long id,
        @NonNull String name
) {
}
