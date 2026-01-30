package com.pms.pojo.da;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 特征重要性实体
 */
@Data
public class FeatureImportance {
    /**
     * 特征名称
     */
    private String featureName;

    /**
     * 重要性得分
     */
    private double importanceScore;
}