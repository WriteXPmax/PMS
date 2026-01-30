package com.pms.pojo.requests;

import com.pms.pojo.ChatMessage;
import lombok.Data;

import java.util.List;

@Data
public class HistoryMsgResponse {
    private String msgType;


    private Long teamId;


    private List<ChatMessage> historyMsgList;


    private String tip;

    private Integer totalCount;
}
