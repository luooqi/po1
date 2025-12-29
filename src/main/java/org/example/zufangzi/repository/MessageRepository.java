package org.example.zufangzi.repository;



import org.example.zufangzi.model.Message;
import org.example.zufangzi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    // 查询用户之间的消息
    List<Message> findBySenderAndReceiverOrderBySendTimeAsc(User sender, User receiver);

    // 查询用户收到的未读消息
    List<Message> findByReceiverAndIsReadFalse(User receiver);

    // 查询与特定房源相关的消息
    List<Message> findByHouseIdOrderBySendTimeAsc(Long houseId);

    // 双向会话消息
    @Query("SELECT m FROM Message m WHERE (m.sender = :u1 AND m.receiver = :u2) OR (m.sender = :u2 AND m.receiver = :u1) ORDER BY m.sendTime ASC")
    List<Message> findConversationBetween(@Param("u1") User u1, @Param("u2") User u2);

    // 查询与某用户有关的所有消息
    @Query("SELECT m FROM Message m WHERE m.sender = :u OR m.receiver = :u")
    List<Message> findInvolving(@Param("u") User u);
}
