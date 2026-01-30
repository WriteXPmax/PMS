package com.pms.controller;

import com.pms.pojo.da.ActiveUserDA;
import com.pms.pojo.da.HighValueTagDA;
import com.pms.pojo.da.MessageCountDA;
import com.pms.pojo.da.ActiveTeamDA;
import com.pms.service.DataAnalysisService;
import com.pms.utils.Result;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("dataAnalysis")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class DataAnalysisController {
    @Resource
    private DataAnalysisService dataAnalysisService;

    @GetMapping("message/count")
    public Result<List<MessageCountDA>> getMessageCountTrend(){
        List<MessageCountDA> data = dataAnalysisService.getMessageCountTrend();
        return Result.ok(data);
    }

    @GetMapping("message/pre/count")
    public Result<List<MessageCountDA>> getPreMessageCount(){
        List<MessageCountDA> data = dataAnalysisService.getPreMessageCount();
        return Result.ok(data);
    }

    @GetMapping("team/active")
    public Result<List<ActiveTeamDA>> getTeamActiveStatus(){
        List<ActiveTeamDA> data = dataAnalysisService.getTeamActiveStatus();
        return Result.ok(data);
    }

    @GetMapping("user/active")
    public Result<List<ActiveUserDA>> getActiveUser(){
        List<ActiveUserDA> data = dataAnalysisService.getActiveUser();
        return Result.ok(data);
    }

    @GetMapping("tags/value")
    public Result<HighValueTagDA> getHighValueTags(){
        HighValueTagDA highValueTagDA = dataAnalysisService.getHighValueTags();
        return Result.ok(highValueTagDA);
    }
}
