package com.pms.utils;

/**
 * 统一返回结果状态信息类
 *
 */
public enum ResultCodeEnum {

    SUCCESS(200,"success"),
    PASSWORDERROR(503,"passwordError"),
    NOTLOGIN(504,"notLogin"),
    PASSWORD_ERROR_TEAM(505,"passwordErrorTeam"),
    IN_USER(506,"inUser"),
    FRIEND_REQUEST_SENT(20001, "friendRequestSent"),
    TEAM_REQUEST_SENT(20002, "teamRequestSent"),
    OVER_MAX_NUM(20003, "overMaxNum"),
    PARAMS_ERROR(40000, "请求参数错误");

    private Integer code;
    private String message;
    private ResultCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    public Integer getCode() {
        return code;
    }
    public String getMessage() {
        return message;
    }
}

