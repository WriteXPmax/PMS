package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.pojo.Friend;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【friend(好友)】的数据库操作Mapper
* @createDate 2026-01-17 21:26:49
* @Entity com.pms.pojo.Friend
*/
public interface FriendMapper extends BaseMapper<Friend> {
    Long getId(Long friendId,Long userId);

    List<Long> getFriendIds(Long userId);

    List<Long> getInviteFriendIds(Long id);
}




