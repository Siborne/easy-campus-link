package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.service.AuthService;
import org.bytefly.security.JwtService;
import org.bytefly.server.web.dto.AuthDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/app/auth")
@RequiredArgsConstructor
public class AppAuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ApiResponse<AuthDtos.LoginResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        AppUser user = authService.register(request.account(), request.nickname(),
                request.password(), request.schoolId());
        return ApiResponse.success(loginResponse(user));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.LoginResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return ApiResponse.success(loginResponse(authService.login(request.account(), request.password())));
    }

    @PostMapping("/wechat")
    public ApiResponse<AuthDtos.LoginResponse> wechat(@Valid @RequestBody AuthDtos.WechatLoginRequest request) {
        String openid = "mock_" + request.code();
        return ApiResponse.success(loginResponse(authService.wechatLogin(openid,
                request.nickname(), request.schoolId())));
    }

    private AuthDtos.LoginResponse loginResponse(AppUser user) {
        String token = jwtService.issue(user.getId(), user.getAccount(), List.of("USER"));
        return new AuthDtos.LoginResponse(token, new AuthDtos.UserSummary(user.getId(),
                user.getNickname(), user.getAvatarUrl(), user.getCertificationStatus(),
                user.getSchoolId(), "USER"));
    }
}
