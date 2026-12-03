package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.PageResponse;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.Announcement;
import org.bytefly.core.domain.entity.AppUser;
import org.bytefly.core.domain.entity.Report;
import org.bytefly.core.domain.entity.StudentCertification;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.domain.enums.TaskStatus;
import org.bytefly.core.mapper.AnnouncementMapper;
import org.bytefly.core.mapper.AppUserMapper;
import org.bytefly.core.mapper.ReportMapper;
import org.bytefly.core.mapper.StudentCertificationMapper;
import org.bytefly.core.mapper.TaskMapper;
import org.bytefly.core.mapper.UserRoleMapper;
import org.bytefly.core.mapper.RoleMapper;
import org.bytefly.core.domain.entity.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AppUserMapper userMapper;
    private final TaskMapper taskMapper;
    private final StudentCertificationMapper certificationMapper;
    private final ReportMapper reportMapper;
    private final AnnouncementMapper announcementMapper;
    private final CertificationService certificationService;
    private final NotificationService notificationService;
    private final TaskService taskService;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    public PageResponse<AppUser> users(Long schoolId, String keyword, long page, long size) {
        LambdaQueryWrapper<AppUser> query = new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getDeleted, false)
                .orderByDesc(AppUser::getCreatedAt);
        if (schoolId != null) {
            query.eq(AppUser::getSchoolId, schoolId);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.and(w -> w.like(AppUser::getNickname, keyword).or().like(AppUser::getAccount, keyword));
        }
        Page<AppUser> result = userMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    public AppUser user(Long id) {
        AppUser user = userMapper.selectById(id);
        if (user == null || Boolean.TRUE.equals(user.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    @Transactional
    public void disableUser(Long userId) {
        AppUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus("DISABLED");
        userMapper.updateById(user);
    }

    @Transactional
    public void enableUser(Long userId) {
        AppUser user = user(userId);
        user.setStatus("ACTIVE");
        userMapper.updateById(user);
    }

    public List<String> roles(Long userId) {
        return userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                        .eq(UserRole::getUserId, userId))
                .stream()
                .map(UserRole::getRoleId)
                .map(roleMapper::selectById)
                .filter(java.util.Objects::nonNull)
                .map(org.bytefly.core.domain.entity.Role::getCode)
                .toList();
    }

    @Transactional
    public void assignRole(Long userId, String roleCode) {
        user(userId);
        org.bytefly.core.domain.entity.Role role = roleMapper.selectOne(
                new LambdaQueryWrapper<org.bytefly.core.domain.entity.Role>()
                        .eq(org.bytefly.core.domain.entity.Role::getCode, roleCode));
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        long exists = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, role.getId()));
        if (exists == 0) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
        }
    }

    public PageResponse<Task> tasks(Long schoolId, String status, long page, long size) {
        LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<Task>()
                .eq(Task::getDeleted, false)
                .orderByDesc(Task::getCreatedAt);
        if (schoolId != null) {
            query.eq(Task::getSchoolId, schoolId);
        }
        if (status != null && !status.isBlank()) {
            query.eq(Task::getStatus, status);
        }
        Page<Task> result = taskMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    public Task task(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在");
        }
        return task;
    }

    @Transactional
    public void forceCloseTask(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在");
        }
        task.setStatus(TaskStatus.CANCELLED.name());
        task.setCancelledAt(LocalDateTime.now());
        task.setCancelReason("管理员关闭");
        task.setUpdatedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        taskService.releaseFrozenPoints(task, "管理员关闭任务解冻积分");
    }

    public PageResponse<StudentCertification> certifications(Long schoolId, String status,
                                                             long page, long size) {
        LambdaQueryWrapper<StudentCertification> query = new LambdaQueryWrapper<StudentCertification>()
                .orderByDesc(StudentCertification::getCreatedAt);
        if (schoolId != null) {
            query.eq(StudentCertification::getSchoolId, schoolId);
        }
        if (status != null && !status.isBlank()) {
            query.eq(StudentCertification::getStatus, status);
        }
        Page<StudentCertification> result = certificationMapper.selectPage(new Page<>(page, size), query);
        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    public StudentCertification certification(Long id) {
        StudentCertification certification = certificationMapper.selectById(id);
        if (certification == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "认证申请不存在");
        }
        return certification;
    }

    public void reviewCertification(Long id, Long reviewerId, boolean approved, String note) {
        certificationService.review(id, reviewerId, approved, note);
    }

    public List<Report> reports(Long schoolId, String status) {
        LambdaQueryWrapper<Report> query = new LambdaQueryWrapper<Report>()
                .orderByDesc(Report::getCreatedAt);
        if (status != null && !status.isBlank()) {
            query.eq(Report::getStatus, status);
        }
        List<Report> reports = reportMapper.selectList(query);
        if (schoolId == null) {
            return reports;
        }
        java.util.Set<Long> userIds = userMapper.selectList(new LambdaQueryWrapper<AppUser>()
                        .eq(AppUser::getSchoolId, schoolId)
                        .eq(AppUser::getDeleted, false))
                .stream().map(AppUser::getId).collect(java.util.stream.Collectors.toSet());
        return reports.stream()
                .filter(report -> "USER".equals(report.getTargetType())
                        ? userIds.contains(report.getTargetId())
                        : userIds.contains(report.getReporterId()))
                .toList();
    }

    @Transactional
    public void handleReport(Long reportId, Long handlerId, String result) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "举报不存在");
        }
        report.setStatus("HANDLED");
        report.setHandledBy(handlerId);
        report.setHandledAt(LocalDateTime.now());
        report.setHandleResult(result);
        report.setUpdatedAt(LocalDateTime.now());
        reportMapper.updateById(report);
        notificationService.send(report.getReporterId(), "REPORT_HANDLED",
                "举报已处理", result, "REPORT", reportId);
    }

    public List<Announcement> announcements(Long schoolId) {
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getDeleted, false)
                .and(w -> w.isNull(Announcement::getSchoolId)
                        .or().eq(Announcement::getSchoolId, schoolId))
                .orderByDesc(Announcement::getPublishedAt));
    }

    @Transactional
    public Announcement createAnnouncement(Long schoolId, String title, String content, Long authorId) {
        Announcement announcement = new Announcement();
        announcement.setSchoolId(schoolId);
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setStatus("PUBLISHED");
        announcement.setPublishedAt(LocalDateTime.now());
        announcement.setCreatedBy(authorId);
        announcement.setCreatedAt(LocalDateTime.now());
        announcement.setUpdatedAt(LocalDateTime.now());
        announcement.setDeleted(false);
        announcementMapper.insert(announcement);
        return announcement;
    }
}
