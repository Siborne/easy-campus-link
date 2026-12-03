package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.Role;
import org.bytefly.core.domain.entity.UserRole;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.RoleMapper;
import org.bytefly.core.mapper.UserRoleMapper;
import org.bytefly.core.service.AuthService;
import org.bytefly.security.CaptchaService;
import org.bytefly.security.JwtService;
import org.bytefly.server.web.dto.AuthDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;
    private final JwtService jwtService;
    private final AppUserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;

    @GetMapping("/captcha")
    public ApiResponse<CaptchaService.CaptchaResult> captcha(@RequestParam String key) {
        return ApiResponse.success(captchaService.create(key));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.LoginResponse> login(@Valid @RequestBody AuthDtos.AdminLoginRequest request) {
        if (!captchaService.verify(request.captchaKey(), request.captchaCode())) {
            throw new BusinessException(ErrorCode.INVALID_CAPTCHA);
        }
        AppUser user = authService.login(request.account(), request.password());
        List<String> roles = userRoleMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserRole>()
                                .eq(UserRole::getUserId, user.getId()))
                .stream()
                .map(UserRole::getRoleId)
                .map(roleMapper::selectById)
                .filter(role -> role != null)
                .map(Role::getCode)
                .toList();
        if (roles.stream().noneMatch(role -> role.equals("SCHOOL_ADMIN") || role.equals("PLATFORM_ADMIN"))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        String token = jwtService.issue(user.getId(), user.getAccount(), roles);
        return ApiResponse.success(new AuthDtos.LoginResponse(token,
                new AuthDtos.UserSummary(user.getId(), user.getNickname(), user.getAvatarUrl(),
                        user.getCertificationStatus(), user.getSchoolId(), roles.get(0))));
    }
}
