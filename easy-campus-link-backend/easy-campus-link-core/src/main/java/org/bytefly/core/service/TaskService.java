package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.PageResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.Category;
import org.bytefly.core.domain.entity.School;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.domain.entity.TaskApplication;
import org.bytefly.core.domain.entity.TaskAttachment;
import org.bytefly.core.domain.enums.ApplicationStatus;
import org.bytefly.core.domain.enums.DurationType;
import org.bytefly.core.domain.enums.TaskStatus;
import org.bytefly.core.domain.enums.TaskType;
import org.bytefly.core.mapper.TaskApplicationMapper;
import org.bytefly.core.mapper.TaskAttachmentMapper;
import org.bytefly.core.mapper.TaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskMapper taskMapper;
    private final TaskAttachmentMapper attachmentMapper;
    private final TaskApplicationMapper applicationMapper;
    private final AppUserMapperFacade userFacade;
    private final SchoolService schoolService;
    private final CategoryService categoryService;
    private final PointsService pointsService;
    private final NotificationService notificationService;
    private final TaskEventService eventService;
    private final SystemConfigService systemConfigService;

    @Transactional
    public Task create(Long publisherId, Long schoolId, Long categoryId, TaskType type,
                       String title, String content, int rewardPoints, String durationType,
                       LocalDateTime expiresAt, List<String> imageUrls) {
        if (type == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "任务类型不能为空");
        }
        int maxReward = pointsService.maxRewardPoints();
        if (rewardPoints < 0 || rewardPoints > maxReward) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                    "悬赏积分必须在 0-" + maxReward + " 之间");
        }
        School school = schoolService.requireSchool(schoolId);
        Category category = categoryService.requireCategory(categoryId);
        if (!"BOTH".equals(category.getTaskType()) && !type.name().equals(category.getTaskType())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "分类与任务类型不匹配");
        }
        LocalDateTime now = LocalDateTime.now();
        if (expiresAt == null || !expiresAt.isAfter(now)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "截止时间必须晚于当前时间");
        }
        AppUser publisher = userFacade.require(publisherId);
        int platformMaxDays = systemConfigService.intValue("task.max_days", school.getMaxTaskDays());
        int schoolMaxDays = Math.min(school.getMaxTaskDays(), platformMaxDays);
        int maxDays = publisher.getMaxTaskDays() != null
                ? Math.min(publisher.getMaxTaskDays(), schoolMaxDays)
                : schoolMaxDays;
        if (expiresAt.isAfter(now.plusDays(maxDays))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                    "任务期限不能超过 " + maxDays + " 天");
        }
        if (DurationType.LONG_TERM.name().equals(durationType) && expiresAt.isBefore(now.plusDays(1))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "长期任务至少需要 1 天期限");
        }
        Task task = new Task();
        task.setSchoolId(schoolId);
        task.setPublisherId(publisherId);
        task.setTaskType(type.name());
        task.setCategoryId(categoryId);
        task.setTitle(title.trim());
        task.setContent(content.trim());
        task.setRewardPoints(rewardPoints);
        task.setStatus(TaskStatus.OPEN.name());
        task.setDurationType(durationType == null ? DurationType.SHORT.name() : durationType);
        task.setExpiresAt(expiresAt);
        task.setAutoConfirmHours(systemConfigService.intValue("task.auto_confirm_hours", 48));
        task.setViewCount(0);
        task.setPayerUserId(type == TaskType.NEED ? publisherId : null);
        task.setPointsFrozen(false);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        task.setDeleted(false);
        taskMapper.insert(task);

        if (imageUrls != null) {
            int sort = 0;
            for (String url : imageUrls) {
                if (url == null || url.isBlank()) {
                    continue;
                }
                TaskAttachment attachment = new TaskAttachment();
                attachment.setTaskId(task.getId());
                attachment.setUrl(url);
                attachment.setMediaType("IMAGE");
                attachment.setSortNo(sort++);
                attachment.setCreatedAt(now);
                attachmentMapper.insert(attachment);
            }
        }
        if (type == TaskType.NEED && rewardPoints > 0) {
            pointsService.freeze(publisherId, task.getId(), rewardPoints);
            task.setPointsFrozen(true);
            taskMapper.updateById(task);
        }
        eventService.record(task.getId(), publisherId, null, TaskStatus.OPEN.name(), "CREATED", null);
        return task;
    }

    public PageResponse<Task> hall(Long schoolId, TaskType type, String keyword,
                                   Long categoryId, long page, long size) {
        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<Task>()
                .eq(Task::getSchoolId, schoolId)
                .eq(Task::getDeleted, false)
                .eq(Task::getStatus, TaskStatus.OPEN.name())
                .gt(Task::getExpiresAt, LocalDateTime.now());
        if (type != null) {
            query.eq(Task::getTaskType, type.name());
        }
        if (keyword != null && !keyword.isBlank()) {
            query.and(w -> w.like(Task::getTitle, keyword).or().like(Task::getContent, keyword));
        }
        if (categoryId != null) {
            query.eq(Task::getCategoryId, categoryId);
        }
        query.orderByDesc(Task::getCreatedAt);
        Page<Task> result = taskMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    public Task detail(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在");
        }
        taskMapper.update(null, new LambdaUpdateWrapper<Task>()
                .eq(Task::getId, id)
                .setSql("view_count = view_count + 1"));
        return task;
    }

    public List<TaskAttachment> attachments(Long taskId) {
        return attachmentMapper.selectList(new LambdaQueryWrapper<TaskAttachment>()
                .eq(TaskAttachment::getTaskId, taskId)
                .orderByAsc(TaskAttachment::getSortNo));
    }

    @Transactional
    public TaskApplication apply(Long taskId, Long applicantId, String message) {
        Task task = requireOpenTask(taskId);
        if (task.getPublisherId().equals(applicantId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不能申请自己发布的任务");
        }
        long existing = applicationMapper.selectCount(new LambdaQueryWrapper<TaskApplication>()
                .eq(TaskApplication::getTaskId, taskId)
                .eq(TaskApplication::getApplicantId, applicantId));
        if (existing > 0) {
            throw new BusinessException(ErrorCode.APPLICATION_EXISTS);
        }
        TaskApplication application = new TaskApplication();
        application.setTaskId(taskId);
        application.setApplicantId(applicantId);
        application.setMessage(message);
        application.setStatus(ApplicationStatus.PENDING.name());
        application.setCreatedAt(LocalDateTime.now());
        application.setUpdatedAt(LocalDateTime.now());
        applicationMapper.insert(application);
        notificationService.send(task.getPublisherId(), "APPLICATION",
                "收到新的申请", "你的任务收到一条申请", "TASK", taskId);
        return application;
    }

    public List<TaskApplication> applications(Long taskId, Long userId) {
        Task task = requireTask(taskId);
        if (!task.getPublisherId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return applicationMapper.selectList(new LambdaQueryWrapper<TaskApplication>()
                .eq(TaskApplication::getTaskId, taskId)
                .orderByDesc(TaskApplication::getCreatedAt));
    }

    public PageResponse<Task> myTasks(Long userId, TaskType type, String role,
                                      long page, long size) {
        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<Task>()
                .eq(Task::getDeleted, false)
                .orderByDesc(Task::getCreatedAt);
        if (type != null) {
            query.eq(Task::getTaskType, type.name());
        }
        if ("PUBLISHER".equalsIgnoreCase(role)) {
            query.eq(Task::getPublisherId, userId);
        } else if ("HELPER".equalsIgnoreCase(role)) {
            query.and(w -> w.and(n -> n.eq(Task::getTaskType, TaskType.NEED.name())
                            .eq(Task::getAcceptedUserId, userId))
                    .or(n -> n.eq(Task::getTaskType, TaskType.OFFER.name())
                            .eq(Task::getPublisherId, userId)));
        } else if ("RECEIVER".equalsIgnoreCase(role)) {
            query.and(w -> w.and(n -> n.eq(Task::getTaskType, TaskType.NEED.name())
                            .eq(Task::getPublisherId, userId))
                    .or(n -> n.eq(Task::getTaskType, TaskType.OFFER.name())
                            .eq(Task::getAcceptedUserId, userId)));
        } else {
            query.and(w -> w.eq(Task::getPublisherId, userId)
                    .or().eq(Task::getAcceptedUserId, userId));
        }
        Page<Task> result = taskMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    public List<TaskApplication> myApplications(Long userId) {
        return applicationMapper.selectList(new LambdaQueryWrapper<TaskApplication>()
                .eq(TaskApplication::getApplicantId, userId)
                .orderByDesc(TaskApplication::getCreatedAt));
    }

    @Transactional
    public Task update(Long taskId, Long actorId, String title, String content,
                       int rewardPoints, String durationType, LocalDateTime expiresAt,
                       List<String> imageUrls) {
        Task task = requireTask(taskId);
        if (!task.getPublisherId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (!TaskStatus.OPEN.name().equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "只有开放中的任务可以修改");
        }
        int maxReward = pointsService.maxRewardPoints();
        if (rewardPoints < 0 || rewardPoints > maxReward) {
            throw new BusinessException(ErrorCode.BAD_REQUEST,
                    "悬赏积分必须在 0-" + maxReward + " 之间");
        }
        if (expiresAt == null || !expiresAt.isAfter(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "截止时间必须晚于当前时间");
        }
        School school = schoolService.requireSchool(task.getSchoolId());
        AppUser publisher = userFacade.require(actorId);
        int platformMaxDays = systemConfigService.intValue("task.max_days", school.getMaxTaskDays());
        int schoolMaxDays = Math.min(school.getMaxTaskDays(), platformMaxDays);
        int maxDays = publisher.getMaxTaskDays() != null
                ? Math.min(publisher.getMaxTaskDays(), schoolMaxDays)
                : schoolMaxDays;
        if (expiresAt.isAfter(LocalDateTime.now().plusDays(maxDays))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "任务期限不能超过 " + maxDays + " 天");
        }
        if (TaskType.NEED.name().equals(task.getTaskType())
                && !java.util.Objects.equals(task.getRewardPoints(), rewardPoints)) {
            releaseFrozenPoints(task, "修改悬赏解冻积分");
            pointsService.freeze(actorId, taskId, rewardPoints);
            task.setPointsFrozen(rewardPoints > 0);
            task.setPayerUserId(actorId);
        }
        task.setTitle(title.trim());
        task.setContent(content.trim());
        task.setRewardPoints(rewardPoints);
        task.setDurationType(durationType == null ? DurationType.SHORT.name() : durationType);
        task.setExpiresAt(expiresAt);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        if (imageUrls != null) {
            attachmentMapper.delete(new LambdaQueryWrapper<TaskAttachment>()
                    .eq(TaskAttachment::getTaskId, taskId));
            int sort = 0;
            for (String url : imageUrls) {
                if (url == null || url.isBlank()) {
                    continue;
                }
                TaskAttachment attachment = new TaskAttachment();
                attachment.setTaskId(taskId);
                attachment.setUrl(url);
                attachment.setMediaType("IMAGE");
                attachment.setSortNo(sort++);
                attachment.setCreatedAt(LocalDateTime.now());
                attachmentMapper.insert(attachment);
            }
        }
        eventService.record(taskId, actorId, TaskStatus.OPEN.name(), TaskStatus.OPEN.name(),
                "UPDATED", null);
        return task;
    }

    @Transactional
    public void softDelete(Long taskId, Long actorId) {
        Task task = requireTask(taskId);
        if (!task.getPublisherId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (!TaskStatus.OPEN.name().equals(task.getStatus())
                && !TaskStatus.CANCELLED.name().equals(task.getStatus())
                && !TaskStatus.EXPIRED.name().equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "任务进行中不能删除");
        }
        releaseFrozenPoints(task, "删除任务解冻积分");
        task.setDeleted(true);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    @Transactional
    public Task acceptApplication(Long taskId, Long publisherId, Long applicationId) {
        Task task = requireTask(taskId);
        if (!task.getPublisherId().equals(publisherId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), TaskStatus.MATCHED);
        TaskApplication application = applicationMapper.selectById(applicationId);
        if (application == null || !application.getTaskId().equals(taskId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请不存在");
        }
        if (!ApplicationStatus.PENDING.name().equals(application.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "该申请已处理");
        }
        if (TaskType.OFFER.name().equals(task.getTaskType()) && task.getRewardPoints() > 0) {
            pointsService.freeze(application.getApplicantId(), taskId, task.getRewardPoints());
            task.setPayerUserId(application.getApplicantId());
            task.setPointsFrozen(true);
        }
        application.setStatus(ApplicationStatus.ACCEPTED.name());
        application.setUpdatedAt(LocalDateTime.now());
        applicationMapper.updateById(application);
        applicationMapper.update(null, new LambdaUpdateWrapper<TaskApplication>()
                .eq(TaskApplication::getTaskId, taskId)
                .ne(TaskApplication::getId, applicationId)
                .eq(TaskApplication::getStatus, ApplicationStatus.PENDING.name())
                .set(TaskApplication::getStatus, ApplicationStatus.REJECTED.name())
                .set(TaskApplication::getUpdatedAt, LocalDateTime.now()));
        task.setStatus(TaskStatus.MATCHED.name());
        task.setAcceptedApplicationId(applicationId);
        task.setAcceptedUserId(application.getApplicantId());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        eventService.record(taskId, publisherId, TaskStatus.OPEN.name(), TaskStatus.MATCHED.name(),
                "APPLICATION_ACCEPTED", "applicationId=" + applicationId);
        notificationService.send(application.getApplicantId(), "APPLICATION_ACCEPTED",
                "申请已通过", "你申请的任务已被选中", "TASK", taskId);
        return task;
    }

    @Transactional
    public Task start(Long taskId, Long actorId) {
        Task task = requireTask(taskId);
        Long helperId = helperId(task);
        if (!helperId.equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), TaskStatus.IN_PROGRESS);
        task.setStatus(TaskStatus.IN_PROGRESS.name());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        eventService.record(taskId, actorId, TaskStatus.MATCHED.name(), TaskStatus.IN_PROGRESS.name(),
                "STARTED", null);
        return task;
    }

    @Transactional
    public Task submit(Long taskId, Long actorId) {
        Task task = requireTask(taskId);
        Long helperId = helperId(task);
        if (!helperId.equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), TaskStatus.SUBMITTED);
        task.setStatus(TaskStatus.SUBMITTED.name());
        task.setSubmittedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        eventService.record(taskId, actorId, TaskStatus.IN_PROGRESS.name(), TaskStatus.SUBMITTED.name(),
                "SUBMITTED", null);
        notificationService.send(receiverId(task), "TASK_SUBMITTED",
                "任务待确认", "帮助方已提交完成，请确认", "TASK", taskId);
        return task;
    }

    @Transactional
    public Task confirm(Long taskId, Long actorId) {
        Task task = requireTask(taskId);
        Long receiverId = receiverId(task);
        if (!receiverId.equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        complete(task, actorId, "RECEIVER_CONFIRMED");
        return task;
    }

    @Transactional
    public Task rejectSubmission(Long taskId, Long actorId) {
        Task task = requireTask(taskId);
        Long receiverId = receiverId(task);
        if (!receiverId.equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), TaskStatus.IN_PROGRESS);
        task.setStatus(TaskStatus.IN_PROGRESS.name());
        task.setSubmittedAt(null);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        eventService.record(taskId, actorId, TaskStatus.SUBMITTED.name(), TaskStatus.IN_PROGRESS.name(),
                "SUBMISSION_REJECTED", null);
        return task;
    }

    @Transactional
    public void autoComplete(Task task) {
        complete(task, null, "AUTO_COMPLETED");
    }

    private void complete(Task task, Long actorId, String eventType) {
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), TaskStatus.COMPLETED);
        Long helperId = helperId(task);
        Long receiverId = receiverId(task);
        task.setStatus(TaskStatus.COMPLETED.name());
        task.setCompletedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        Long payerId = task.getPayerUserId() == null ? task.getPublisherId() : task.getPayerUserId();
        pointsService.transfer(payerId, helperId, task.getId(), task.getRewardPoints(),
                Boolean.TRUE.equals(task.getPointsFrozen()));
        task.setPointsFrozen(false);
        taskMapper.updateById(task);
        AppUser helper = userFacade.require(helperId);
        helper.setCompletedCount(helper.getCompletedCount() + 1);
        userFacade.update(helper);
        eventService.record(task.getId(), actorId, TaskStatus.SUBMITTED.name(), TaskStatus.COMPLETED.name(),
                eventType, null);
        notificationService.send(receiverId, "TASK_COMPLETED",
                "任务已完成", "任务已完成，感谢你的参与", "TASK", task.getId());
        if (!receiverId.equals(helperId)) {
            notificationService.send(helperId, "TASK_COMPLETED",
                    "任务已完成", "任务已完成，悬赏积分已到账", "TASK", task.getId());
        }
    }

    @Transactional
    public Task cancel(Long taskId, Long actorId, String reason) {
        Task task = requireTask(taskId);
        boolean isPublisher = task.getPublisherId().equals(actorId);
        boolean isHelper = task.getAcceptedUserId() != null && task.getAcceptedUserId().equals(actorId);
        if (!isPublisher && !isHelper) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        TaskStatus target = TaskStatus.CANCELLED;
        TaskStateMachine.assertTransition(TaskStatus.valueOf(task.getStatus()), target);
        task.setStatus(target.name());
        task.setCancelledAt(LocalDateTime.now());
        task.setCancelReason(reason);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        releaseFrozenPoints(task, "任务取消解冻积分");
        eventService.record(taskId, actorId, null, target.name(), "CANCELLED", reason);
        return task;
    }

    @Transactional
    public void releaseFrozenPoints(Task task, String note) {
        if (!Boolean.TRUE.equals(task.getPointsFrozen())) {
            return;
        }
        Long payerId = task.getPayerUserId() == null ? task.getPublisherId() : task.getPayerUserId();
        pointsService.release(payerId, task.getId(), task.getRewardPoints(), note);
        task.setPointsFrozen(false);
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    public Long helperId(Task task) {
        Long helperId = TaskType.NEED.name().equals(task.getTaskType())
                ? task.getAcceptedUserId() : task.getPublisherId();
        if (helperId == null) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "任务没有帮助方");
        }
        return helperId;
    }

    public Long receiverId(Task task) {
        Long receiverId = TaskType.NEED.name().equals(task.getTaskType())
                ? task.getPublisherId() : task.getAcceptedUserId();
        if (receiverId == null) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE, "任务没有需求方");
        }
        return receiverId;
    }

    public Task requireTask(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在");
        }
        return task;
    }

    private Task requireOpenTask(Long id) {
        Task task = requireTask(id);
        if (!TaskStatus.OPEN.name().equals(task.getStatus())) {
            throw new BusinessException(ErrorCode.TASK_NOT_OPEN);
        }
        if (task.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.TASK_NOT_OPEN, "任务已过期");
        }
        return task;
    }
}
