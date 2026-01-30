package com.pms.pojo.requests;

import lombok.Data;

@Data
public class FriendRequest {
    private Long userId;
    private Long friendId;
}
