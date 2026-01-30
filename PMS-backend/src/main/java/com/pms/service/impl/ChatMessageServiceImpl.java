package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.pojo.ChatMessage;
import com.pms.pojo.message.GroupChatMessage;
import com.pms.pojo.vo.ChatMessageVO;
import com.pms.pojo.vo.ChatMessageWithTagsVO;
import com.pms.pojo.vo.ChatMessageWithUser;
import com.pms.service.ChatMessageService;
import com.pms.mapper.ChatMessageMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【chat_message(聊天消息表)】的数据库操作Service实现
* @createDate 2026-01-10 14:15:13
*/
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage>
    implements ChatMessageService{
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private ChatMessageMapper chatMessageMapper;
    //redis前缀
    private static final String REDIS_MSG_KEY_PREFIX = "pms:save:message:cache:";
    //批量入库阈值
    private static final int BATCH_SAVE_THRESHOLD = 20;
    @Override
    public boolean insertMessageCache(GroupChatMessage groupChatMessage,boolean isQuit) throws ParseException {
        // 1. 校验参数
        if (groupChatMessage == null || groupChatMessage.getTeamId() == null || groupChatMessage.getUserId() == null) {
            return false;
        }
        Long teamId = groupChatMessage.getTeamId();
        String redisKey = REDIS_MSG_KEY_PREFIX + teamId;

        // 2. 单条消息存入 Redis List（LPUSH：向列表尾部添加元素，保证 FIFO）
        if(!isQuit){
            ChatMessage chatMessage = getChatMessage(groupChatMessage);
            redisTemplate.opsForList().rightPush(redisKey, chatMessage);
            System.out.println("【Redis 缓存】队伍 " + teamId + " 缓存用户消息，当前缓存数量：" + getRedisMsgCount(teamId));
        }

        long count = getRedisMsgCount(teamId);
        // 3. 达到阈值，触发异步批量入库
        if (count >= BATCH_SAVE_THRESHOLD || (isQuit && count>0)) {
            List<ChatMessage> batchMsgList = getBatchMsgFromRedis(teamId);
            if (!batchMsgList.isEmpty()) {
                this.insertMessage(batchMsgList);
            }
        }
        return true;
    }

    @Async
    @Override
    public boolean insertMessage(List<ChatMessage> msgList) {
        if (msgList == null) {
            return false;
        }

        try {
            // 批量插入数据库
            this.saveBatch(msgList);
            System.out.println("【批量入库】成功，入库数量：" + msgList.size());
        } catch (Exception e) {
            System.err.println("【批量入库】失败：" + e.getMessage());
            // 入库失败，将消息放回 Redis 缓存（重试机制）
            if (!msgList.isEmpty()) {
                for (ChatMessage msg : msgList) {
                    Long teamId = msg.getTeamId();
                    if (teamId != null) {
                        String redisKey = REDIS_MSG_KEY_PREFIX + teamId;
                        redisTemplate.opsForList().rightPush(redisKey, msg);
                    }
                }
            }
        }
        return true;
    }

    @Override
    public List<ChatMessage> getHistoryMessage(long teamId) {
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("team_id", teamId);
        queryWrapper.orderByAsc("send_time");


        return this.list(queryWrapper);
    }

    @Override
    public List<ChatMessageVO> getChatMessageWithName() {
        List<ChatMessageVO> list = chatMessageMapper.selectChatMessages();
        return list;
    }

    @Override
    public List<ChatMessageWithUser> getUserChatMessage() {
        List<ChatMessageWithUser> list = chatMessageMapper.selectUserChatMessages();
        return list;
    }

    @Override
    public List<ChatMessageWithTagsVO> getChatMessageWithTags() {
        List<ChatMessageWithTagsVO> list = chatMessageMapper.selectChatMessagesWithTags();
        return list;
    }

    private ChatMessage getChatMessage(GroupChatMessage groupChatMessage) throws ParseException {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setTeamId(groupChatMessage.getTeamId());
        chatMessage.setUserId(groupChatMessage.getUserId());
        chatMessage.setMsgContent(groupChatMessage.getMsgContent());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date sendTime = sdf.parse(groupChatMessage.getSendTime());
        chatMessage.setSendTime(sendTime);

        return chatMessage;
    }

    private long getRedisMsgCount(Long teamId) {
        String redisKey = REDIS_MSG_KEY_PREFIX + teamId;
        Long count = redisTemplate.opsForList().size(redisKey);
        return count == null ? 0 : count;
    }

    //从 Redis 中批量读取指定队伍的所有消息，并清空已读取消息
    private List<ChatMessage> getBatchMsgFromRedis(Long teamId) {
        String redisKey = REDIS_MSG_KEY_PREFIX + teamId;
        List<ChatMessage> batchMsgList = new ArrayList<>();

        try {
            // 1. 读取 Redis List 中所有消息（0：起始索引，-1：结束索引，代表所有元素）
            List<Object> msgObjectList = redisTemplate.opsForList().range(redisKey, 0, -1);
            if (msgObjectList == null || msgObjectList.isEmpty()) {
                return batchMsgList;
            }

            // 2. 转换为 ChatMessage 列表（Redis 序列化时已保留类型，直接强转）
            for (Object obj : msgObjectList) {
                batchMsgList.add((ChatMessage) obj);
            }

            // 3. 清空 Redis List 中已读取的消息（LTRIM：保留索引 [batchSize, -1]，此处直接清空所有）
            // 原子操作：避免读取后有新消息插入，导致重复清空
            redisTemplate.opsForList().trim(redisKey, batchMsgList.size(), -1);

        } catch (Exception e) {
            System.err.println("【Redis 批量读取】失败：" + e.getMessage());
        }

        return batchMsgList;
    }
}




