package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytefly.core.domain.entity.Task;
import org.bytefly.core.domain.enums.TaskStatus;
import org.bytefly.core.mapper.TaskMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class TaskLifecycleScheduler {

    private final TaskMapper taskMapper;
    private final TaskService taskService;
    private final TaskEventService eventService;
    private final DistributedLockService lockService;

    @Scheduled(fixedDelay = 60_000)
    public void tick() {
        lockService.withLock("scheduler:task-lifecycle", Duration.ofSeconds(55), () -> {
            expireOpenTasks();
            autoCompleteSubmittedTasks();
        });
    }

    private void expireOpenTasks() {
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getStatus, TaskStatus.OPEN.name())
                .eq(Task::getDeleted, false)
                .lt(Task::getExpiresAt, LocalDateTime.now()));
        for (Task task : tasks) {
            task.setStatus(TaskStatus.EXPIRED.name());
            task.setUpdatedAt(LocalDateTime.now());
            taskMapper.updateById(task);
            taskService.releaseFrozenPoints(task, "任务过期解冻积分");
            eventService.record(task.getId(), null, TaskStatus.OPEN.name(),
                    TaskStatus.EXPIRED.name(), "EXPIRED", null);
        }
    }

    private void autoCompleteSubmittedTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getStatus, TaskStatus.SUBMITTED.name())
                .eq(Task::getDeleted, false)
                .isNotNull(Task::getSubmittedAt));
        for (Task task : tasks) {
            if (task.getSubmittedAt().plusHours(task.getAutoConfirmHours()).isAfter(now)) {
                continue;
            }
            try {
                taskService.autoComplete(task);
            } catch (RuntimeException exception) {
                log.warn("Auto complete task {} failed", task.getId(), exception);
            }
        }
    }
}
