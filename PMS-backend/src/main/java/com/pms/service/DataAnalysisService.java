package com.pms.service;

import com.pms.pojo.da.ActiveUserDA;
import com.pms.pojo.da.HighValueTagDA;
import com.pms.pojo.da.MessageCountDA;
import com.pms.pojo.da.ActiveTeamDA;

import java.util.List;

//数据分析服务类
public interface DataAnalysisService {
    List<MessageCountDA> getMessageCountTrend();

    List<MessageCountDA> getPreMessageCount();

    List<ActiveTeamDA> getTeamActiveStatus();

    List<ActiveUserDA> getActiveUser();

    HighValueTagDA getHighValueTags();
}
