package org.bytefly.server.web;

import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.PointsAccount;
import org.bytefly.core.domain.entity.PointsLedger;
import org.bytefly.core.mapper.PointsLedgerMapper;
import org.bytefly.core.service.AdminService;
import org.bytefly.core.service.AuditLogService;
import org.bytefly.core.service.PointsService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.AdminDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminUserOpsController {

    private final AdminService adminService;
    private final PointsService pointsService;
    private final PointsLedgerMapper ledgerMapper;
    private final AuditLogService auditLogService;
    private final AdminScope adminScope;
    private final CurrentUser currentUser;

    @PostMapping("/users/{id}/enable")
    public ApiResponse<Void> enable(@PathVariable Long id) {
        adminScope.assertSchool(adminService.user(id).getSchoolId());
        adminService.enableUser(id);
        auditLogService.record(currentUser.id(), "USER_ENABLE", "USER", id, null, null, null);
        return ApiResponse.success();
    }

    @GetMapping("/users/{id}/points")
    public ApiResponse<PointsAccount> points(@PathVariable Long id) {
        adminScope.assertSchool(adminService.user(id).getSchoolId());
        return ApiResponse.success(pointsService.find(id));
    }

    @GetMapping("/users/{id}/points/ledger")
    public ApiResponse<List<PointsLedger>> ledger(@PathVariable Long id) {
        adminScope.assertSchool(adminService.user(id).getSchoolId());
        return ApiResponse.success(ledgerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PointsLedger>()
                        .eq(PointsLedger::getUserId, id)
                        .orderByDesc(PointsLedger::getCreatedAt)));
    }

    @PostMapping("/users/{id}/points/adjust")
    public ApiResponse<PointsAccount> adjustPoints(@PathVariable Long id,
                                                   @RequestBody AdminDtos.PointsAdjustRequest request) {
        adminScope.assertSchool(adminService.user(id).getSchoolId());
        pointsService.adjust(id, request.amount(), request.note());
        auditLogService.record(currentUser.id(), "POINTS_ADJUST", "USER", id, null,
                "{\"amount\":" + request.amount() + "}", null);
        return ApiResponse.success(pointsService.find(id));
    }

    @GetMapping("/users/{id}/roles")
    public ApiResponse<List<String>> roles(@PathVariable Long id) {
        adminScope.assertSchool(adminService.user(id).getSchoolId());
        return ApiResponse.success(adminService.roles(id));
    }

    @PostMapping("/users/{id}/roles")
    public ApiResponse<Void> assignRole(@PathVariable Long id,
                                        @RequestBody AdminDtos.RoleRequest request) {
        if (!adminScope.isPlatformAdmin() && !"USER".equals(request.roleCode())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "仅平台管理员可分配管理员角色");
        }
        if (!adminScope.isPlatformAdmin()) {
            adminScope.assertSchool(adminService.user(id).getSchoolId());
        }
        adminService.assignRole(id, request.roleCode());
        auditLogService.record(currentUser.id(), "ROLE_ASSIGN", "USER", id, null,
                "{\"role\":\"" + request.roleCode() + "\"}", null);
        return ApiResponse.success();
    }
}
