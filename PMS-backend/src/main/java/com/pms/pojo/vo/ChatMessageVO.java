package com.pms.pojo.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class ChatMessageVO {
    private Long id;

    private Long teamId;

    private String teamName;

    private Long userId;

    private String userName;

    private String msgContent;

    private Date sendTime;
}
