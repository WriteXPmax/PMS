package com.pms.pojo.requests;

import lombok.Data;

@Data
public class UpdatePasswordRequest {
    private Long id;

    private String oldPassword;

    private String newPassword;
}
