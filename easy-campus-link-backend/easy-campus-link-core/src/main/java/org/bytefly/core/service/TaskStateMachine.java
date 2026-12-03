package org.bytefly.core.service;

import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.enums.TaskStatus;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class TaskStateMachine {

    private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED = Map.of(
            TaskStatus.OPEN, EnumSet.of(TaskStatus.MATCHED, TaskStatus.CANCELLED, TaskStatus.EXPIRED),
            TaskStatus.MATCHED, EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.CANCELLED),
            TaskStatus.IN_PROGRESS, EnumSet.of(TaskStatus.SUBMITTED, TaskStatus.CANCELLED),
            TaskStatus.SUBMITTED, EnumSet.of(TaskStatus.COMPLETED, TaskStatus.IN_PROGRESS)
    );

    private TaskStateMachine() {
    }

    public static void assertTransition(TaskStatus from, TaskStatus to) {
        if (!ALLOWED.getOrDefault(from, Set.of()).contains(to)) {
            throw new BusinessException(ErrorCode.INVALID_TASK_STATE,
                    "任务不能从 " + from + " 变更为 " + to);
        }
    }
}
