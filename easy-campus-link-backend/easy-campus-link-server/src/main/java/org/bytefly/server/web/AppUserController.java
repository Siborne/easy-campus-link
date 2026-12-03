package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.PointsAccount;
import org.bytefly.core.domain.entity.PointsLedger;
import org.bytefly.core.domain.entity.StudentCertification;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.PointsLedgerMapper;
import org.bytefly.core.service.CertificationService;
import org.bytefly.core.service.PointsService;
import org.bytefly.core.service.SchoolService;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.UserDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/app/users")
@RequiredArgsConstructor
public class AppUserController {

    private final AppUserMapper userMapper;
    private final PointsService pointsService;
    private final PointsLedgerMapper ledgerMapper;
    private final CertificationService certificationService;
    private final SchoolService schoolService;
    private final CurrentUser currentUser;

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        return ApiResponse.success(profile(userMapper.selectById(currentUser.id())));
    }

    @PatchMapping("/me")
    public ApiResponse<Map<String, Object>> update(@Valid @RequestBody UserDtos.UpdateProfileRequest request) {
        AppUser user = userMapper.selectById(currentUser.id());
        user.setNickname(request.nickname());
        user.setAvatarUrl(request.avatarUrl());
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.maxTaskDays() != null) {
            if (request.maxTaskDays() < 1 || request.maxTaskDays() > 365) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "任务期限上限必须在 1-365 天之间");
            }
            if (user.getSchoolId() != null) {
                int schoolMax = schoolService.requireSchool(user.getSchoolId()).getMaxTaskDays();
                if (request.maxTaskDays() > schoolMax) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST,
                            "任务期限上限不能超过学校的 " + schoolMax + " 天");
                }
            }
            user.setMaxTaskDays(request.maxTaskDays());
        }
        userMapper.updateById(user);
        return ApiResponse.success(profile(user));
    }

    @GetMapping("/me/points")
    public ApiResponse<PointsAccount> points() {
        return ApiResponse.success(pointsService.find(currentUser.id()));
    }

    @GetMapping("/me/points/ledger")
    public ApiResponse<List<PointsLedger>> ledger() {
        return ApiResponse.success(ledgerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PointsLedger>()
                        .eq(PointsLedger::getUserId, currentUser.id())
                        .orderByDesc(PointsLedger::getCreatedAt)));
    }

    @PostMapping("/me/certification")
    public ApiResponse<StudentCertification> certification(
            @Valid @RequestBody UserDtos.CertificationRequest request) {
        return ApiResponse.success(certificationService.submit(currentUser.id(),
                request.schoolId(), request.studentNo(), request.realName(),
                request.className(), request.evidenceUrl()));
    }

    @GetMapping("/me/certification")
    public ApiResponse<StudentCertification> latestCertification() {
        return ApiResponse.success(certificationService.latest(currentUser.id()));
    }

    private Map<String, Object> profile(AppUser user) {
        java.util.HashMap<String, Object> view = new java.util.HashMap<>();
        view.put("id", user.getId());
        view.put("schoolId", user.getSchoolId());
        view.put("account", user.getAccount());
        view.put("nickname", user.getNickname());
        view.put("avatarUrl", user.getAvatarUrl());
        view.put("gender", user.getGender());
        view.put("phone", user.getPhone());
        view.put("email", user.getEmail());
        view.put("certificationStatus", user.getCertificationStatus());
        view.put("status", user.getStatus());
        view.put("ratingAvg", user.getRatingAvg());
        view.put("ratingCount", user.getRatingCount());
        view.put("completedCount", user.getCompletedCount());
        view.put("maxTaskDays", user.getMaxTaskDays());
        view.put("createdAt", user.getCreatedAt());
        return view;
    }
}
