package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.core.domain.entity.Announcement;
import org.bytefly.core.domain.entity.Category;
import org.bytefly.core.domain.entity.Notification;
import org.bytefly.core.domain.entity.Report;
import org.bytefly.core.domain.entity.Review;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.service.AdminService;
import org.bytefly.core.service.CategoryService;
import org.bytefly.core.service.NotificationQueryService;
import org.bytefly.core.service.RankingService;
import org.bytefly.core.service.ReportService;
import org.bytefly.core.service.ReviewService;
import org.bytefly.core.service.SchoolService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.UserDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/app")
@RequiredArgsConstructor
public class AppMiscController {

    private final SchoolService schoolService;
    private final CategoryService categoryService;
    private final RankingService rankingService;
    private final ReviewService reviewService;
    private final NotificationQueryService notificationQueryService;
    private final ReportService reportService;
    private final AdminService adminService;
    private final CurrentUser currentUser;

    @GetMapping("/schools")
    public ApiResponse<List<School>> schools() {
        return ApiResponse.success(schoolService.listEnabled());
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories(@RequestParam Long schoolId,
                                                  @RequestParam String taskType) {
        return ApiResponse.success(categoryService.list(schoolId, taskType));
    }

    @GetMapping("/rankings/{dimension}")
    public ApiResponse<List<Map<String, Object>>> rankings(@PathVariable String dimension,
                                                           @RequestParam(required = false) Long schoolId,
                                                           @RequestParam(defaultValue = "ALL") String period,
                                                           @RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.success(switch (dimension.toLowerCase()) {
            case "points" -> rankingService.points(schoolId, period, limit);
            case "completion" -> rankingService.completion(schoolId, period, limit);
            case "rating" -> rankingService.rating(schoolId, period, limit);
            default -> throw new IllegalArgumentException("未知榜单维度");
        });
    }

    @PostMapping("/tasks/{taskId}/reviews")
    public ApiResponse<Review> review(@PathVariable Long taskId,
                                      @Valid @RequestBody UserDtos.ReviewRequest request) {
        return ApiResponse.success(reviewService.review(taskId, currentUser.id(),
                request.score(), request.content()));
    }

    @GetMapping("/users/{userId}/reviews")
    public ApiResponse<List<Review>> reviews(@PathVariable Long userId) {
        return ApiResponse.success(reviewService.received(userId));
    }

    @GetMapping("/notifications")
    public ApiResponse<List<Notification>> notifications() {
        return ApiResponse.success(notificationQueryService.list(currentUser.id()));
    }

    @GetMapping("/notifications/unread-count")
    public ApiResponse<Long> unread() {
        return ApiResponse.success(notificationQueryService.unreadCount(currentUser.id()));
    }

    @PostMapping("/notifications/{id}/read")
    public ApiResponse<Void> readNotification(@PathVariable Long id) {
        notificationQueryService.markRead(id, currentUser.id());
        return ApiResponse.success();
    }

    @PostMapping("/reports")
    public ApiResponse<Report> report(@Valid @RequestBody UserDtos.ReportRequest request) {
        return ApiResponse.success(reportService.create(currentUser.id(), request.targetType(),
                request.targetId(), request.reason(), request.evidenceUrls()));
    }

    @GetMapping("/announcements")
    public ApiResponse<List<Announcement>> announcements(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.success(adminService.announcements(schoolId));
    }
}
