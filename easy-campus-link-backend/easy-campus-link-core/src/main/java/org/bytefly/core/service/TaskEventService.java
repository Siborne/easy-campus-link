package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import org.bytefly.core.domain.entity.TaskEvent;
import org.bytefly.core.mapper.TaskEventMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TaskEventService {

    private final TaskEventMapper taskEventMapper;

    public void record(Long taskId, Long actorId, String from, String to, String eventType, String note) {
        TaskEvent event = new TaskEvent();
        event.setTaskId(taskId);
        event.setActorId(actorId);
        event.setFromStatus(from);
        event.setToStatus(to);
        event.setEventType(eventType);
        event.setNote(note);
        event.setCreatedAt(LocalDateTime.now());
        taskEventMapper.insert(event);
    }
}
