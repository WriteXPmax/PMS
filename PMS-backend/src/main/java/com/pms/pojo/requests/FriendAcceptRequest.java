package com.pms.pojo.requests;

import lombok.Data;

@Data
public class FriendAcceptRequest {
    private Long userId;
    private Long friendId;
    private Integer friendStatus;
}
