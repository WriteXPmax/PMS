package com.pms.pojo.message;

import lombok.Data;

import java.util.Date;

/**
 * 群聊消息实体类
 */
@Data
public class GroupChatMessage {
    // 消息类型枚举（系统消息/用户普通消息）
    public enum MsgType {
        SYSTEM_MSG, // 系统消息
        USER_MSG    // 用户普通消息
    }

    // 核心字段
    /**
     * 关联队伍ID）
     */
    private Long teamId;

    /**
     * 发送人用户ID
     */
    private Long userId;

    /**
     * 消息内容
     */
    private String msgContent;

    /**
     * 消息发送时间
     */
    private String sendTime;
    /**
     * 消息类型
     */
    private MsgType msgType;

    public GroupChatMessage(Long teamId, Long userId, String msgContent, String sendTime, MsgType msgType) {
        this.teamId = teamId;
        this.userId = userId;
        this.msgContent = msgContent;
        this.sendTime = sendTime;
        this.msgType = msgType;
    }
}
