package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.api.PageResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AuditLog;
import org.bytefly.core.domain.entity.Category;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.domain.entity.SystemConfig;
import org.bytefly.core.domain.entity.TaskComment;
import org.bytefly.core.mapper.CategoryMapper;
import org.bytefly.core.mapper.SchoolMapper;
import org.bytefly.core.service.AuditLogService;
import org.bytefly.core.service.RankingService;
import org.bytefly.core.service.SchoolService;
import org.bytefly.core.service.SystemConfigService;
import org.bytefly.core.service.TaskCommentService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.AdminDtos;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminOpsController {

    private final SchoolService schoolService;
    private final SchoolMapper schoolMapper;
    private final CategoryMapper categoryMapper;
    private final SystemConfigService configService;
    private final AuditLogService auditLogService;
    private final RankingService rankingService;
    private final TaskCommentService commentService;
    private final AdminScope adminScope;
    private final CurrentUser currentUser;

    @GetMapping("/schools")
    public ApiResponse<List<School>> schools() {
        if (adminScope.isPlatformAdmin()) {
            return ApiResponse.success(schoolMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<School>()
                            .eq(School::getDeleted, false)
                            .orderByAsc(School::getName)));
        }
        return ApiResponse.success(List.of(schoolService.requireSchool(adminScope.schoolId())));
    }

    @PostMapping("/schools")
    public ApiResponse<School> createSchool(@Valid @RequestBody AdminDtos.SchoolRequest request) {
        requirePlatform();
        School school = new School();
        school.setName(request.name());
        school.setCity(request.city());
        school.setAddress(request.address());
        school.setLogoUrl(request.logoUrl());
        school.setStatus(request.status() == null ? "ENABLED" : request.status());
        school.setMaxTaskDays(request.maxTaskDays() == null ? 30 : request.maxTaskDays());
        school.setAutoCertification(Boolean.TRUE.equals(request.autoCertification()));
        school.setDeleted(false);
        school.setCreatedAt(LocalDateTime.now());
        school.setUpdatedAt(LocalDateTime.now());
        schoolMapper.insert(school);
        auditLogService.record(currentUser.id(), "SCHOOL_CREATE", "SCHOOL", school.getId(),
                null, "{\"name\":\"" + school.getName() + "\"}", null);
        return ApiResponse.success(school);
    }

    @PatchMapping("/schools/{id}")
    public ApiResponse<School> updateSchool(@PathVariable Long id,
                                            @Valid @RequestBody AdminDtos.SchoolRequest request) {
        requirePlatform();
        School school = schoolService.requireSchool(id);
        school.setName(request.name());
        school.setCity(request.city());
        school.setAddress(request.address());
        school.setLogoUrl(request.logoUrl());
        if (request.status() != null) {
            school.setStatus(request.status());
        }
        if (request.maxTaskDays() != null) {
            school.setMaxTaskDays(request.maxTaskDays());
        }
        if (request.autoCertification() != null) {
            school.setAutoCertification(request.autoCertification());
        }
        school.setUpdatedAt(LocalDateTime.now());
        schoolMapper.updateById(school);
        auditLogService.record(currentUser.id(), "SCHOOL_UPDATE", "SCHOOL", id, null,
                "{\"name\":\"" + school.getName() + "\"}", null);
        return ApiResponse.success(school);
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories(@RequestParam(required = false) Long schoolId,
                                                  @RequestParam(required = false) String taskType) {
        Long scoped = adminScope.effectiveSchoolId(schoolId);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category> query =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                        .eq(Category::getDeleted, false)
                        .and(w -> w.isNull(Category::getSchoolId)
                                .or().eq(Category::getSchoolId, scoped))
                        .orderByAsc(Category::getSortNo);
        if (taskType != null && !taskType.isBlank()) {
            query.and(w -> w.eq(Category::getTaskType, "BOTH")
                    .or().eq(Category::getTaskType, taskType));
        }
        return ApiResponse.success(categoryMapper.selectList(query));
    }

    @PostMapping("/categories")
    public ApiResponse<Category> createCategory(@Valid @RequestBody AdminDtos.CategoryRequest request) {
        Long schoolId = adminScope.effectiveSchoolId(request.schoolId());
        Category category = new Category();
        category.setSchoolId(schoolId);
        category.setParentId(request.parentId());
        category.setName(request.name());
        category.setTaskType(request.taskType() == null ? "BOTH" : request.taskType());
        category.setIcon(request.icon());
        category.setSortNo(request.sortNo() == null ? 0 : request.sortNo());
        category.setEnabled(request.enabled() == null || request.enabled());
        category.setDeleted(false);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.insert(category);
        return ApiResponse.success(category);
    }

    @PatchMapping("/categories/{id}")
    public ApiResponse<Category> updateCategory(@PathVariable Long id,
                                                @Valid @RequestBody AdminDtos.CategoryRequest request) {
        Category category = categoryMapper.selectById(id);
        if (category == null || Boolean.TRUE.equals(category.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        if (category.getSchoolId() != null) {
            adminScope.assertSchool(category.getSchoolId());
        } else if (!adminScope.isPlatformAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "学校管理员不能修改平台分类");
        }
        category.setName(request.name());
        category.setTaskType(request.taskType() == null ? category.getTaskType() : request.taskType());
        category.setIcon(request.icon());
        category.setSortNo(request.sortNo() == null ? category.getSortNo() : request.sortNo());
        category.setEnabled(request.enabled() == null ? category.getEnabled() : request.enabled());
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
        return ApiResponse.success(category);
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        if (category.getSchoolId() != null) {
            adminScope.assertSchool(category.getSchoolId());
        } else {
            requirePlatform();
        }
        category.setDeleted(true);
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
        return ApiResponse.success();
    }

    @GetMapping("/configs")
    public ApiResponse<List<SystemConfig>> configs() {
        requirePlatform();
        return ApiResponse.success(configService.list());
    }

    @PutMapping("/configs/{key}")
    public ApiResponse<SystemConfig> updateConfig(@PathVariable String key,
                                                  @Valid @RequestBody AdminDtos.ConfigRequest request) {
        requirePlatform();
        SystemConfig config = configService.update(key, request.value(), request.description(),
                currentUser.id());
        auditLogService.record(currentUser.id(), "CONFIG_UPDATE", "CONFIG", null, null,
                "{\"key\":\"" + key + "\"}", null);
        return ApiResponse.success(config);
    }

    @GetMapping("/audit-logs")
    public ApiResponse<PageResponse<AuditLog>> auditLogs(@RequestParam(required = false) String action,
                                                         @RequestParam(defaultValue = "1") long page,
                                                         @RequestParam(defaultValue = "20") long size) {
        requirePlatform();
        return ApiResponse.success(auditLogService.list(action, page, size));
    }

    @GetMapping("/rankings/{dimension}")
    public ApiResponse<List<Map<String, Object>>> rankings(@PathVariable String dimension,
                                                           @RequestParam(required = false) Long schoolId,
                                                           @RequestParam(defaultValue = "ALL") String period,
                                                           @RequestParam(defaultValue = "50") int limit) {
        Long scoped = adminScope.effectiveSchoolId(schoolId);
        return ApiResponse.success(switch (dimension.toLowerCase()) {
            case "points" -> rankingService.points(scoped, period, limit);
            case "completion" -> rankingService.completion(scoped, period, limit);
            case "rating" -> rankingService.rating(scoped, period, limit);
            default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "未知榜单维度");
        });
    }

    @GetMapping("/comments")
    public ApiResponse<List<TaskComment>> comments(@RequestParam Long taskId) {
        return ApiResponse.success(commentService.list(taskId));
    }

    @DeleteMapping("/comments/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentService.delete(id, currentUser.id(), true);
        return ApiResponse.success();
    }

    private void requirePlatform() {
        if (!adminScope.isPlatformAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "仅平台管理员可操作");
        }
    }
}
