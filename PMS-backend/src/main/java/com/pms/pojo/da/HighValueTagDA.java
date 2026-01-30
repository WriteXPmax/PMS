package com.pms.pojo.da;

import lombok.Data;

import java.util.List;

/**
 * 最外层根实体：接收Flask接口返回的高价值Tag完整结果
 */
@Data

public class HighValueTagDA {
    /**
     * 用户Tag分析结果
     */
    private List<TagDetail> userTagDetail;

    /**
     * 用户Tag分析的特征值
     */
    private List<FeatureImportance> userFeatureImportance;

    /**
     * 团队Tag分析结果
     */
    private List<TagDetail> teamTagDetail;

    /**
     * 团队Tag分析的特征值
     */
    private List<FeatureImportance> teamFeatureImportance;
}