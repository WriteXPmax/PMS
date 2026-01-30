package com.pms.pojo.vo;

import lombok.Data;

@Data
public class TagVO {
    /**
     * id
     */
    private Long id;

    /**
     * 标签名称
     */
    private String tagName;

    /**
     * 种类id
     */
    private Long typeId;

    /**
     * 种类名字
     */
    private String typeName;


}
