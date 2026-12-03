package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.common.api.PageResponse;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.domain.entity.TaskApplication;
import org.bytefly.core.domain.entity.TaskAttachment;
import org.bytefly.core.domain.entity.TaskComment;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.enums.TaskType;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.service.TaskCommentService;
import org.bytefly.core.service.TaskService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.TaskDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/app/tasks")
@RequiredArgsConstructor
public class AppTaskController {

    private final TaskService taskService;
    private final TaskCommentService commentService;
    private final AppUserMapper userMapper;
    private final CurrentUser currentUser;

    @GetMapping
    public ApiResponse<PageResponse<Task>> hall(@RequestParam Long schoolId,
                                                @RequestParam(required = false) TaskType taskType,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(taskService.hall(schoolId, taskType, keyword, categoryId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Task> detail(@PathVariable Long id) {
        return ApiResponse.success(taskService.detail(id));
    }

    @GetMapping("/{id}/images")
    public ApiResponse<List<TaskAttachment>> images(@PathVariable Long id) {
        return ApiResponse.success(taskService.attachments(id));
    }

    @GetMapping("/{id}/comments")
    public ApiResponse<List<TaskComment>> comments(@PathVariable Long id) {
        return ApiResponse.success(commentService.list(id));
    }

    @PostMapping("/{id}/comments")
    public ApiResponse<TaskComment> comment(@PathVariable Long id,
                                            @Valid @RequestBody TaskDtos.CommentRequest request) {
        return ApiResponse.success(commentService.create(id, currentUser.id(), request.content()));
    }

    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable Long commentId) {
        commentService.delete(commentId, currentUser.id(), currentUser.hasRole("PLATFORM_ADMIN"));
        return ApiResponse.success();
    }

    @PostMapping
    public ApiResponse<Task> create(@Valid @RequestBody TaskDtos.CreateTaskRequest request) {
        return ApiResponse.success(taskService.create(currentUser.id(), request.schoolId(),
                request.categoryId(), request.taskType(), request.title(), request.content(),
                request.rewardPoints(), request.durationType(), request.expiresAt(),
                request.imageUrls()));
    }

    @PostMapping("/{id}/applications")
    public ApiResponse<TaskApplication> apply(@PathVariable Long id,
                                              @Valid @RequestBody TaskDtos.ApplyRequest request) {
        return ApiResponse.success(taskService.apply(id, currentUser.id(), request.message()));
    }

    @GetMapping("/{id}/applications")
    public ApiResponse<List<TaskDtos.ApplicationView>> applications(@PathVariable Long id) {
        return ApiResponse.success(taskService.applications(id, currentUser.id()).stream()
                .map(this::applicationView)
                .toList());
    }

    @PostMapping("/{id}/applications/{applicationId}/accept")
    public ApiResponse<Task> accept(@PathVariable Long id, @PathVariable Long applicationId) {
        return ApiResponse.success(taskService.acceptApplication(id, currentUser.id(), applicationId));
    }

    @PostMapping("/{id}/start")
    public ApiResponse<Task> start(@PathVariable Long id) {
        return ApiResponse.success(taskService.start(id, currentUser.id()));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Task> submit(@PathVariable Long id) {
        return ApiResponse.success(taskService.submit(id, currentUser.id()));
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<Task> confirm(@PathVariable Long id) {
        return ApiResponse.success(taskService.confirm(id, currentUser.id()));
    }

    @PostMapping("/{id}/reject-submission")
    public ApiResponse<Task> rejectSubmission(@PathVariable Long id) {
        return ApiResponse.success(taskService.rejectSubmission(id, currentUser.id()));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Task> cancel(@PathVariable Long id,
                                    @Valid @RequestBody TaskDtos.CancelRequest request) {
        return ApiResponse.success(taskService.cancel(id, currentUser.id(), request.reason()));
    }

    @PatchMapping("/{id}")
    public ApiResponse<Task> update(@PathVariable Long id,
                                    @Valid @RequestBody TaskDtos.UpdateTaskRequest request) {
        return ApiResponse.success(taskService.update(id, currentUser.id(), request.title(),
                request.content(), request.rewardPoints(), request.durationType(),
                request.expiresAt(), request.imageUrls()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.softDelete(id, currentUser.id());
        return ApiResponse.success();
    }

    @GetMapping("/mine/published")
    public ApiResponse<PageResponse<Task>> mine(@RequestParam(required = false) TaskType taskType,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(taskService.myTasks(currentUser.id(), taskType, "PUBLISHER", page, size));
    }

    @GetMapping("/mine/helping")
    public ApiResponse<PageResponse<Task>> helping(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(taskService.myTasks(currentUser.id(), null, "HELPER", page, size));
    }

    @GetMapping("/mine/applications")
    public ApiResponse<List<TaskDtos.ApplicationView>> myApplications() {
        return ApiResponse.success(taskService.myApplications(currentUser.id()).stream()
                .map(this::applicationView)
                .toList());
    }

    private TaskDtos.ApplicationView applicationView(TaskApplication application) {
        AppUser applicant = userMapper.selectById(application.getApplicantId());
        return new TaskDtos.ApplicationView(application.getId(), application.getTaskId(),
                application.getApplicantId(),
                applicant == null ? "未知用户" : applicant.getNickname(),
                applicant == null ? "NONE" : applicant.getCertificationStatus(),
                application.getMessage(), application.getStatus(), application.getCreatedAt());
    }
}
