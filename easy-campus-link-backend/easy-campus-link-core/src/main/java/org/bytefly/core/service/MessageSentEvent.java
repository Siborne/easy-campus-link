package org.bytefly.core.service;

import org.bytefly.core.domain.entity.Message;

public record MessageSentEvent(Message message) {
}
