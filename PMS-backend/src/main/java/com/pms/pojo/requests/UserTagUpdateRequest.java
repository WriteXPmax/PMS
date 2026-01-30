package com.pms.pojo.requests;

import lombok.Data;

@Data
public class UserTagUpdateRequest {
    private Long id;
    private String tags;
}
