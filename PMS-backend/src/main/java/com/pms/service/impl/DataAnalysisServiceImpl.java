package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pms.pojo.ChatMessage;
import com.pms.pojo.da.ActiveUserDA;
import com.pms.pojo.da.HighValueTagDA;
import com.pms.pojo.da.MessageCountDA;
import com.pms.pojo.vo.*;
import com.pms.pojo.da.ActiveTeamDA;
import com.pms.service.ChatMessageService;
import com.pms.service.DataAnalysisService;
import com.pms.service.UserTeamService;
import com.pms.utils.GsonUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

//数据分析服务类
@Service
public class DataAnalysisServiceImpl implements DataAnalysisService {
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private ChatMessageService chatMessageService;
    @Resource
    private UserTeamService userTeamService;

    // 从application.yml中读取配置项：flask.api.root-url
    @Value("${flask.api.root-url}")
    private String flaskRootApiUrl; // 不再使用硬编码，改为动态读取配置

    //平台消息总趋势
    @Override
    public List<MessageCountDA> getMessageCountTrend() {
        try {
            //准备数据和请求头
            QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("send_time", "msg_content");
            List<ChatMessage> list = chatMessageService.list(queryWrapper);
            if(list == null) throw new RuntimeException("list 为空");
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            //封装请求体和请求头
            HttpEntity<List<ChatMessage>> httpEntity = new HttpEntity<>(list,httpHeaders);

            //向python服务发送请求，得到结果
            String flaskResponse = restTemplate.postForObject(flaskRootApiUrl+"getMessageTrend",httpEntity,String.class);
            List<MessageCountDA> messageCountDAList = GsonUtil.fromJsonToList(flaskResponse,MessageCountDA.class);

            return messageCountDAList;
        } catch (Exception e) {
            throw new RuntimeException("调用Python Flask服务失败，异常信息：" + e.getMessage(), e);
        }
    }

    //)队伍未来消息预测值
    @Override
    public List<MessageCountDA> getPreMessageCount() {
        try {
            //准备数据和请求头
            QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
            queryWrapper.select("send_time", "msg_content");
            List<ChatMessage> list = chatMessageService.list(queryWrapper);
            if(list == null) throw new RuntimeException("list 为空");
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            //封装请求体和请求头
            HttpEntity<List<ChatMessage>> httpEntity = new HttpEntity<>(list,httpHeaders);

            //向python服务发送请求，得到结果
            String flaskResponse = restTemplate.postForObject(flaskRootApiUrl+"getPreMessageCount",httpEntity,String.class);
            List<MessageCountDA> messageCountDAList = GsonUtil.fromJsonToList(flaskResponse,MessageCountDA.class);

            return messageCountDAList;
        } catch (Exception e) {
            throw new RuntimeException("调用Python Flask服务失败，异常信息：" + e.getMessage(), e);
        }
    }

    //分类活跃队伍
    @Override
    public List<ActiveTeamDA> getTeamActiveStatus() {
        try {
            //准备数据和请求头
            List<ChatMessageVO> list = chatMessageService.getChatMessageWithName();
            List<TeamCount> countList = userTeamService.getTeamTotalUserCount();
            ChatMessageWithTeamCountVO chatMessageWithTeamCount = new ChatMessageWithTeamCountVO(list,countList);
            if(list == null) throw new RuntimeException("list 为空");
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            //封装请求体和请求头
            HttpEntity<ChatMessageWithTeamCountVO> httpEntity = new HttpEntity<>(chatMessageWithTeamCount,httpHeaders);

            //向python服务发送请求，得到结果
            String flaskResponse = restTemplate.postForObject(flaskRootApiUrl+"getTeamActiveStatus",httpEntity,String.class);
            List<ActiveTeamDA> teamActiveList = GsonUtil.fromJsonToList(flaskResponse, ActiveTeamDA.class);

            return teamActiveList;


        } catch (Exception e) {
            throw new RuntimeException("调用Python Flask服务失败，异常信息：" + e.getMessage(), e);
        }
    }

    //分类活跃用户
    @Override
    public List<ActiveUserDA> getActiveUser() {
        try {
            //准备数据和请求头
            List<ChatMessageWithUser> list = chatMessageService.getUserChatMessage();
            if(list == null) throw new RuntimeException("list 为空");
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            //封装请求体和请求头
            HttpEntity<List<ChatMessageWithUser>> httpEntity = new HttpEntity<>(list,httpHeaders);

            //向python服务发送请求，得到结果
            String flaskResponse = restTemplate.postForObject(flaskRootApiUrl+"getActiveUser",httpEntity,String.class);
            List<ActiveUserDA> activeUserList = GsonUtil.fromJsonToList(flaskResponse, ActiveUserDA.class);

            return activeUserList;
        } catch (Exception e) {
            throw new RuntimeException("调用Python Flask服务失败，异常信息：" + e.getMessage(), e);
        }
    }

    @Override
    public HighValueTagDA getHighValueTags() {
        try {
            //准备数据和请求头
            List<ChatMessageWithTagsVO> list = chatMessageService.getChatMessageWithTags();
            if(list == null) throw new RuntimeException("list 为空");
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);

            //封装请求体和请求头
            HttpEntity<List<ChatMessageWithTagsVO>> httpEntity = new HttpEntity<>(list,httpHeaders);

            //向python服务发送请求，得到结果
            String flaskResponse = restTemplate.postForObject(flaskRootApiUrl+"getHighValueTags",httpEntity,String.class);
            HighValueTagDA highValueTagDA = GsonUtil.fromJson(flaskResponse,HighValueTagDA.class);

            return highValueTagDA;
        } catch (Exception e) {
            throw new RuntimeException("调用Python Flask服务失败，异常信息：" + e.getMessage(), e);
        }
    }
}
