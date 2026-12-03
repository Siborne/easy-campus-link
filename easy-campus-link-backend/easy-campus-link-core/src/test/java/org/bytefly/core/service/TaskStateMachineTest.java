package org.bytefly.core.service;

import org.bytefly.common.error.BusinessException;
import org.bytefly.core.domain.enums.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskStateMachineTest {

    @Test
    void allowsHappyPath() {
        assertThatCode(() -> TaskStateMachine.assertTransition(TaskStatus.OPEN, TaskStatus.MATCHED))
                .doesNotThrowAnyException();
        assertThatCode(() -> TaskStateMachine.assertTransition(TaskStatus.MATCHED, TaskStatus.IN_PROGRESS))
                .doesNotThrowAnyException();
        assertThatCode(() -> TaskStateMachine.assertTransition(TaskStatus.IN_PROGRESS, TaskStatus.SUBMITTED))
                .doesNotThrowAnyException();
        assertThatCode(() -> TaskStateMachine.assertTransition(TaskStatus.SUBMITTED, TaskStatus.COMPLETED))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsIllegalTransitions() {
        assertThatThrownBy(() -> TaskStateMachine.assertTransition(TaskStatus.OPEN, TaskStatus.COMPLETED))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> TaskStateMachine.assertTransition(TaskStatus.COMPLETED, TaskStatus.OPEN))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> TaskStateMachine.assertTransition(TaskStatus.EXPIRED, TaskStatus.MATCHED))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void allowsRejectSubmissionBackToProgress() {
        assertThatCode(() -> TaskStateMachine.assertTransition(TaskStatus.SUBMITTED, TaskStatus.IN_PROGRESS))
                .doesNotThrowAnyException();
    }
}
