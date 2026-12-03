package org.bytefly.server.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bytefly.core.domain.entity.NotificationOutbox;
import org.bytefly.core.service.DistributedLockService;
import org.bytefly.core.service.NotificationOutboxService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxWorker {

    private final NotificationOutboxService outboxService;
    private final DistributedLockService lockService;
    private final NotificationSender notificationSender;

    @Scheduled(fixedDelay = 15_000)
    public void dispatch() {
        lockService.withLock("scheduler:notification-outbox", Duration.ofSeconds(12), () -> {
            for (NotificationOutbox outbox : outboxService.pending(50)) {
                try {
                    notificationSender.send(outbox, outboxService.payload(outbox));
                    outboxService.markSent(outbox.getId());
                } catch (RuntimeException exception) {
                    log.warn("Dispatch notification {} failed", outbox.getId(), exception);
                    outboxService.markFailed(outbox.getId(), exception.getMessage());
                }
            }
        });
    }
}
