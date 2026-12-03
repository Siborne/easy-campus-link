package org.bytefly.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.bytefly.common.error.BusinessException;
import org.bytefly.common.error.ErrorCode;
import org.bytefly.core.domain.entity.Conversation;
import org.bytefly.core.domain.entity.Message;
import org.bytefly.core.domain.entity.MessageAttachment;
import org.bytefly.core.mapper.ConversationMapper;
import org.bytefly.core.mapper.MessageAttachmentMapper;
import org.bytefly.core.mapper.MessageMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final MessageAttachmentMapper attachmentMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Conversation getOrCreateConversation(Long userId, Long peerId) {
        if (userId.equals(peerId)) {
            throw new BusinessException(ErrorCode.CONVERSATION_INVALID);
        }
        long low = Math.min(userId, peerId);
        long high = Math.max(userId, peerId);
        Conversation conversation = conversationMapper.selectOne(new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getUserLowId, low)
                .eq(Conversation::getUserHighId, high));
        if (conversation != null) {
            return conversation;
        }
        conversation = new Conversation();
        conversation.setUserLowId(low);
        conversation.setUserHighId(high);
        conversation.setLowUnread(0);
        conversation.setHighUnread(0);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);
        return conversation;
    }

    @Transactional
    public Message send(Long senderId, Long receiverId, String content, List<String> imageUrls) {
        Conversation conversation = getOrCreateConversation(senderId, receiverId);
        Message message = new Message();
        message.setConversationId(conversation.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageType(imageUrls == null || imageUrls.isEmpty() ? "TEXT" : "MIXED");
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        message.setDeleted(false);
        messageMapper.insert(message);

        if (imageUrls != null) {
            for (String url : imageUrls) {
                MessageAttachment attachment = new MessageAttachment();
                attachment.setMessageId(message.getId());
                attachment.setUrl(url);
                attachment.setMediaType("IMAGE");
                attachment.setCreatedAt(LocalDateTime.now());
                attachmentMapper.insert(attachment);
            }
        }
        boolean senderIsLow = senderId.equals(conversation.getUserLowId());
        conversationMapper.update(null, new LambdaUpdateWrapper<Conversation>()
                .eq(Conversation::getId, conversation.getId())
                .set(Conversation::getLastMessageId, message.getId())
                .set(Conversation::getLastMessageAt, message.getCreatedAt())
                .setSql(senderIsLow ? "high_unread = high_unread + 1" : "low_unread = low_unread + 1"));
        eventPublisher.publishEvent(new MessageSentEvent(message));
        return message;
    }

    public List<Conversation> conversations(Long userId) {
        return conversationMapper.selectList(new LambdaQueryWrapper<Conversation>()
                .and(w -> w.eq(Conversation::getUserLowId, userId).or().eq(Conversation::getUserHighId, userId))
                .orderByDesc(Conversation::getLastMessageAt));
    }

    public List<Message> messages(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || (!conversation.getUserLowId().equals(userId)
                && !conversation.getUserHighId().equals(userId))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getDeleted, false)
                .orderByAsc(Message::getId));
    }

    public List<MessageAttachment> attachments(Long messageId) {
        return attachmentMapper.selectList(new LambdaQueryWrapper<MessageAttachment>()
                .eq(MessageAttachment::getMessageId, messageId)
                .orderByAsc(MessageAttachment::getId));
    }

    @Transactional
    public void markRead(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "会话不存在");
        }
        if (!conversation.getUserLowId().equals(userId) && !conversation.getUserHighId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getReceiverId, userId)
                .isNull(Message::getReadAt)
                .set(Message::getReadAt, LocalDateTime.now()));
        boolean isLow = conversation.getUserLowId().equals(userId);
        conversationMapper.update(null, new LambdaUpdateWrapper<Conversation>()
                .eq(Conversation::getId, conversationId)
                .set(isLow ? Conversation::getLowUnread : Conversation::getHighUnread, 0));
    }
}
