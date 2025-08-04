    package com.devteria.electric.dto.request;

    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.Size;
    import lombok.*;
    import lombok.experimental.FieldDefaults;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public class UserCreationRequest {

        @NotBlank(message = "USERNAME_REQUIRED")
        @Size(min = 4, message = "USERNAME_TOO_SHORT")
        String username;

        @NotBlank(message = "PASSWORD_REQUIRED")
        @Size(min = 6, message = "PASSWORD_TOO_SHORT")
        String password;

        @NotBlank(message = "ROLE_REQUIRED")
        String role;
    }
