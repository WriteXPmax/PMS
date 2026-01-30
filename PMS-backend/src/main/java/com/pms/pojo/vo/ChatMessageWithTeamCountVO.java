package com.pms.pojo.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 新的消息传输VO（包含原有消息数据和队伍总人数，传给Python）
 */
@Data
public class ChatMessageWithTeamCountVO {
    //数据
    private List<ChatMessageVO> data;

    //队伍总数
    private List<TeamCount> teamUserCount;

    public ChatMessageWithTeamCountVO(List<ChatMessageVO> data, List<TeamCount> teamUserCount) {
        this.data = data;
        this.teamUserCount = teamUserCount;
    }
}