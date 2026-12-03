package org.bytefly.server.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.api.ApiResponse;
import org.bytefly.core.domain.entity.Conversation;
import org.bytefly.core.domain.entity.Message;
import org.bytefly.core.domain.entity.MessageAttachment;
import org.bytefly.core.service.MessageService;
import org.bytefly.security.CurrentUser;
import org.bytefly.server.web.dto.UserDtos;
import org.bytefly.server.web.dto.MessageDtos;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/app/messages")
@RequiredArgsConstructor
public class AppMessageController {

    private final MessageService messageService;
    private final CurrentUser currentUser;

    @GetMapping("/conversations")
    public ApiResponse<List<Conversation>> conversations() {
        return ApiResponse.success(messageService.conversations(currentUser.id()));
    }

    @PostMapping("/conversations")
    public ApiResponse<Conversation> conversation(@RequestParam Long peerId) {
        return ApiResponse.success(messageService.getOrCreateConversation(currentUser.id(), peerId));
    }

    @GetMapping("/conversations/{id}")
    public ApiResponse<List<MessageDtos.MessageView>> messages(@PathVariable Long id) {
        return ApiResponse.success(messageService.messages(id, currentUser.id()).stream()
                .map(this::view).toList());
    }

    @PostMapping
    public ApiResponse<MessageDtos.MessageView> send(@Valid @RequestBody UserDtos.MessageRequest request) {
        return ApiResponse.success(view(messageService.send(currentUser.id(), request.receiverId(),
                request.content(), request.imageUrls())));
    }

    @PostMapping("/conversations/{id}/read")
    public ApiResponse<Void> read(@PathVariable Long id) {
        messageService.markRead(id, currentUser.id());
        return ApiResponse.success();
    }

    private MessageDtos.MessageView view(Message message) {
        List<String> images = messageService.attachments(message.getId()).stream()
                .map(MessageAttachment::getUrl)
                .toList();
        return new MessageDtos.MessageView(message.getId(), message.getConversationId(),
                message.getSenderId(), message.getReceiverId(), message.getMessageType(),
                message.getContent(), message.getReadAt(), message.getCreatedAt(), images);
    }
}
