package com.pms.pojo.requests;

import lombok.Data;

@Data
public class TeamAcceptRequest {
    private Long userId;
    private Long teamId;
    private Integer status;
}
