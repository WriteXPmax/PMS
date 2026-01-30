package com.pms.pojo.da;

import lombok.Data;

/**
 * 队伍活跃状态VO
 */
@Data // lombok注解，自动生成get/set/toString，需引入lombok依赖
public class ActiveTeamDA {
    /**
     * 队伍ID
     */
    private Integer teamId;

    /**
     * 队伍名称
     */
    private String teamName;

    /**
     * 活跃成员数
     */
    private Integer activeMemberCount;

    /**
     * 有效消息总数
     */
    private Integer validMessageCount;

    /**
     * 人均有效消息数
     */
    private Double perPersonMessageCount;

    /**
     * 成员活跃率
     */
    private Double memberActiveRate;
}