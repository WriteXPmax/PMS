package com.pms.service;

import com.pms.pojo.Friend;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.requests.FriendAcceptRequest;
import com.pms.pojo.requests.FriendRequest;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【friend(好友)】的数据库操作Service
* @createDate 2026-01-17 21:26:49
*/
public interface FriendService extends IService<Friend> {
    List<Friend> getWaitAcceptFriends(Long userId);

    int addFriend(FriendRequest friendRequest);

    int acceptFriend(FriendAcceptRequest friendAcceptRequest);

    int deleteFriend(FriendRequest friendRequest);

    List<Long> getFriendIds(Long userId);

    List<Long> getInviteFriendIds(Long id);

    List<Long> getNoFriendIds(Long userId);

    boolean isRequestSent(FriendRequest friendRequest);

    int getFriendNum(Long id);
}
