package com.pms.pojo.requests;

import lombok.Data;

@Data
public class InviteTeamRequest {
    private Long userId;
    private Long teamId;
}
