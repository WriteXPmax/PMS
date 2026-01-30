package com.pms.pojo.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ChatMessageWithTagsVO {
    private Long id;

    private Long teamId;

    private String teamName;

    private String teamTags;

    private Long userId;

    private String userName;

    private String userTags;

    private String msgContent;

    private Date sendTime;
}
