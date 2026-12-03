package org.bytefly.server.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 4, max = 32) String account,
            @NotBlank @Size(min = 2, max = 20) String nickname,
            @NotBlank @Size(min = 6, max = 64) String password,
            Long schoolId
    ) {
    }

    public record LoginRequest(
            @NotBlank String account,
            @NotBlank String password
    ) {
    }

    public record AdminLoginRequest(
            @NotBlank String account,
            @NotBlank String password,
            @NotBlank String captchaKey,
            @NotBlank String captchaCode
    ) {
    }

    public record WechatLoginRequest(
            @NotBlank String code,
            String nickname,
            Long schoolId
    ) {
    }

    public record LoginResponse(String token, UserSummary user) {
    }

    public record UserSummary(Long id, String nickname, String avatarUrl,
                              String certificationStatus, Long schoolId,
                              String role) {
    }
}
