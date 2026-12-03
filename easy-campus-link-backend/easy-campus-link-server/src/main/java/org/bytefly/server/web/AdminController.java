package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.api.PageResponse;
import org.bytefly.core.domain.entity.Announcement;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.Report;
import org.bytefly.core.domain.entity.StudentCertification;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.service.AdminService;
import org.bytefly.core.service.DashboardService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.UserDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final DashboardService dashboardService;
    private final CurrentUser currentUser;
    private final AdminScope adminScope;

    @GetMapping("/users")
    public ApiResponse<PageResponse<Map<String, Object>>> users(@RequestParam(required = false) Long schoolId,
                                                    @RequestParam(required = false) String keyword,
                                                    @RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "20") long size) {
        PageResponse<AppUser> result = adminService.users(adminScope.effectiveSchoolId(schoolId),
                keyword, page, size);
        return ApiResponse.success(new PageResponse<>(result.records().stream().map(this::safeUser).toList(),
                result.total(), result.page(), result.size()));
    }

    @PostMapping("/users/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id) {
        AppUser user = adminService.user(id);
        adminScope.assertSchool(user.getSchoolId());
        adminService.disableUser(id);
        return ApiResponse.success();
    }

    @GetMapping("/tasks")
    public ApiResponse<PageResponse<Task>> tasks(@RequestParam(required = false) Long schoolId,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(adminService.tasks(adminScope.effectiveSchoolId(schoolId),
                status, page, size));
    }

    @PostMapping("/tasks/{id}/close")
    public ApiResponse<Void> closeTask(@PathVariable Long id) {
        Task task = adminService.task(id);
        adminScope.assertSchool(task.getSchoolId());
        adminService.forceCloseTask(id);
        return ApiResponse.success();
    }

    @GetMapping("/certifications")
    public ApiResponse<PageResponse<StudentCertification>> certifications(
            @RequestParam(required = false) Long schoolId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(adminService.certifications(
                adminScope.effectiveSchoolId(schoolId), status, page, size));
    }

    @PostMapping("/certifications/{id}/review")
    public ApiResponse<Void> reviewCertification(@PathVariable Long id,
                                                 @Valid @RequestBody UserDtos.ReviewCertificationRequest request) {
        adminScope.assertSchool(adminService.certification(id).getSchoolId());
        adminService.reviewCertification(id, currentUser.id(), request.approved(), request.note());
        return ApiResponse.success();
    }

    @GetMapping("/reports")
    public ApiResponse<List<Report>> reports(@RequestParam(required = false) String status) {
        return ApiResponse.success(adminService.reports(adminScope.effectiveSchoolId(null), status));
    }

    @PostMapping("/reports/{id}/handle")
    public ApiResponse<Void> handleReport(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.handleReport(id, currentUser.id(), body.getOrDefault("result", "已处理"));
        return ApiResponse.success();
    }

    @GetMapping("/announcements")
    public ApiResponse<List<Announcement>> announcements(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.success(adminService.announcements(adminScope.effectiveSchoolId(schoolId)));
    }

    @PostMapping("/announcements")
    public ApiResponse<Announcement> createAnnouncement(
            @Valid @RequestBody UserDtos.AnnouncementRequest request) {
        Long schoolId = adminScope.effectiveSchoolId(request.schoolId());
        return ApiResponse.success(adminService.createAnnouncement(schoolId,
                request.title(), request.content(), currentUser.id()));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.success(Map.of(
                "users", adminService.users(adminScope.effectiveSchoolId(null), null, 1, 1).total(),
                "tasks", adminService.tasks(adminScope.effectiveSchoolId(null), null, 1, 1).total(),
                "certifications", adminService.certifications(
                        adminScope.effectiveSchoolId(null), "PENDING", 1, 1).total(),
                "reports", adminService.reports(adminScope.effectiveSchoolId(null), "PENDING").size()
        ));
    }

    @GetMapping("/dashboard/metrics")
    public ApiResponse<Map<String, Object>> dashboardMetrics(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.success(dashboardService.metrics(adminScope.effectiveSchoolId(schoolId)));
    }

    private Map<String, Object> safeUser(AppUser user) {
        java.util.HashMap<String, Object> view = new java.util.HashMap<>();
        view.put("id", user.getId());
        view.put("schoolId", user.getSchoolId());
        view.put("account", user.getAccount());
        view.put("nickname", user.getNickname());
        view.put("avatarUrl", user.getAvatarUrl());
        view.put("certificationStatus", user.getCertificationStatus());
        view.put("status", user.getStatus());
        view.put("ratingAvg", user.getRatingAvg());
        view.put("completedCount", user.getCompletedCount());
        view.put("createdAt", user.getCreatedAt());
        return view;
    }
}
