package com.pms.pojo.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ChatMessageWithUser {
    private Long id;
    private Long userId;

    private String userName;

    private String msgContent;

    private Date sendTime;
}
