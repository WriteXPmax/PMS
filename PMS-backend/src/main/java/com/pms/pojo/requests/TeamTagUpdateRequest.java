package com.pms.pojo.requests;

import lombok.Data;

@Data
public class TeamTagUpdateRequest {
    private Long id;
    private String tags;
}
