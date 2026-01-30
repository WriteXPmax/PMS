package com.pms.pojo.da;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 有价值的标签
 */
@Data
public class TagDetail {
    /**
     * 标签名称
     */
    private String tagName;

    /**
     * 价值得分
     */
    private double valueScore;

    /**
     * 价值等级
     */
    private String valueGrade;
}