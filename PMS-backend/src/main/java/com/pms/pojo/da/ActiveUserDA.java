package com.pms.pojo.da;

import lombok.Data;

@Data
public class ActiveUserDA {
    private Long userId;
    private String userName;
    private Long msgCount;

}
