package com.pms.mapper;

import com.pms.pojo.ChatMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.pojo.vo.ChatMessageVO;
import com.pms.pojo.vo.ChatMessageWithTagsVO;
import com.pms.pojo.vo.ChatMessageWithUser;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【chat_message(聊天消息表)】的数据库操作Mapper
* @createDate 2026-01-10 14:15:13
* @Entity com.pms.pojo.GroupChatMessage
*/
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    List<ChatMessageVO> selectChatMessages();

    List<ChatMessageWithUser> selectUserChatMessages();
    List<ChatMessageWithTagsVO> selectChatMessagesWithTags();
}




