package com.pms.service;

import com.pms.pojo.ChatMessage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.message.GroupChatMessage;
import com.pms.pojo.vo.ChatMessageVO;
import com.pms.pojo.vo.ChatMessageWithTagsVO;
import com.pms.pojo.vo.ChatMessageWithUser;

import java.text.ParseException;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【chat_message(聊天消息表)】的数据库操作Service
* @createDate 2026-01-10 14:15:13
*/
public interface ChatMessageService extends IService<ChatMessage> {
    boolean insertMessageCache(GroupChatMessage groupChatMessage, boolean isQuit) throws ParseException;

    boolean insertMessage(List<ChatMessage> msgList);

    List<ChatMessage> getHistoryMessage(long teamId);

    List<ChatMessageVO> getChatMessageWithName();

    List<ChatMessageWithUser> getUserChatMessage();

    List<ChatMessageWithTagsVO> getChatMessageWithTags();
}
