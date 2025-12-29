package org.example.zufangzi.service;



import org.example.zufangzi.model.Message;
import java.util.List;

public interface MessageService {
    /**
     * 保存消息
     */
    Message saveMessage(Long senderId, Long receiverId, Long houseId, String content);

    /**
     * 获取用户之间的消息列表
     */
    List<Message> getMessagesBetweenUsers(Long userId1, Long userId2);

    /**
     * 获取用户的未读消息
     */
    List<Message> getUnreadMessages(Long receiverId);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId);

    /**
     * 获取特定房源的相关消息
     */
    List<Message> getMessagesByHouseId(Long houseId);

    /**
     * 获取与指定用户相关的所有消息（作为发送者或接收者）
     */
    List<Message> getAllInvolving(Long userId);
}
