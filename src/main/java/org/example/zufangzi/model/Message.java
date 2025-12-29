package org.example.zufangzi.model;


import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;  // 发送者

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private User receiver;  // 接收者

    @ManyToOne
    @JoinColumn(name = "house_id")
    private House house;  // 关联房源

    private String content;  // 消息内容

    private boolean isRead = false;  // 是否已读

    @CreationTimestamp
    private Date sendTime;  // 发送时间

    @CreationTimestamp
    @Column(name = "create_time")
    private Date createTime;

    @org.hibernate.annotations.UpdateTimestamp
    @Column(name = "update_time")
    private Date updateTime;

    // 手动添加必要的getter和setter方法（Lombok注解处理器问题的临时解决方案）
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public House getHouse() {
        return house;
    }

    public void setHouse(House house) {
        this.house = house;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}

