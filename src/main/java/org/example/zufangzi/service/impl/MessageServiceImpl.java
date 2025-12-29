package org.example.zufangzi.service.impl;


import org.example.zufangzi.model.House;
import org.example.zufangzi.model.Message;
import org.example.zufangzi.model.User;
import org.example.zufangzi.repository.HouseRepository;
import org.example.zufangzi.repository.MessageRepository;
import org.example.zufangzi.repository.UserRepository;
import org.example.zufangzi.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Override
    @Transactional
    public Message saveMessage(Long senderId, Long receiverId, Long houseId, String content) {
        try {
            // 获取发送者
            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("发送者不存在"));

            // 获取接收者
            User receiver = userRepository.findById(receiverId)
                    .orElseThrow(() -> new RuntimeException("接收者不存在"));

            // 获取关联房源
            House house = null;
            if (houseId != null) {
                house = houseRepository.findById(houseId)
                        .orElseThrow(() -> new RuntimeException("房源不存在"));
            }

            // 创建消息对象
            Message message = new Message();
            message.setSender(sender);
            message.setReceiver(receiver);
            message.setHouse(house);
            message.setContent(content);
            message.setRead(false);

            // 保存消息
            Message saved = messageRepository.save(message);
            System.out.println("MessageServiceImpl: Saved message " + saved.getId());
            return saved;
        } catch (Exception e) {
            System.err.println("MessageServiceImpl: Save failed - " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public List<Message> getMessagesBetweenUsers(Long userId1, Long userId2) {
        User user1 = userRepository.findById(userId1)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        User user2 = userRepository.findById(userId2)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return messageRepository.findConversationBetween(user1, user2);
    }

    @Override
    public List<Message> getUnreadMessages(Long receiverId) {
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return messageRepository.findByReceiverAndIsReadFalse(receiver);
    }

    @Override
    @Transactional
    public void markAsRead(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息不存在"));

        message.setRead(true);
        messageRepository.save(message);
    }

    @Override
    public List<Message> getMessagesByHouseId(Long houseId) {
        return messageRepository.findByHouseIdOrderBySendTimeAsc(houseId);
    }

    @Override
    public List<Message> getAllInvolving(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return messageRepository.findInvolving(u);
    }
}
