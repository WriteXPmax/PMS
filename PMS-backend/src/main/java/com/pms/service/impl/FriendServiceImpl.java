package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.mapper.UserMapper;
import com.pms.mapper.UserTeamMapper;
import com.pms.pojo.Friend;
import com.pms.pojo.requests.FriendAcceptRequest;
import com.pms.pojo.requests.FriendRequest;
import com.pms.service.FriendService;
import com.pms.mapper.FriendMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【friend(好友)】的数据库操作Service实现
* @createDate 2026-01-17 21:26:49
*/
@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend>
    implements FriendService{
    @Resource
    private FriendMapper friendMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private UserTeamMapper userTeamMapper;


    @Override
    public List<Friend> getWaitAcceptFriends(Long userId) {
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        queryWrapper.eq("friend_status",2);
        queryWrapper.eq("is_delete","0");

        List<Friend> friends = list(queryWrapper);

        return friends;
    }

    //邀请别人成为队友
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addFriend(FriendRequest friendRequest) {
        Friend friend = new Friend();
        friend.setFriendStatus(0);

        friend.setFriendId(friendRequest.getFriendId());
        friend.setUserId(friendRequest.getUserId());
        int result = friendMapper.insert(friend);

        return result;
    }

    //同意和拒绝
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int acceptFriend(FriendAcceptRequest friendAcceptRequest) {
        if(friendAcceptRequest.getFriendStatus() != 1 && friendAcceptRequest.getFriendStatus() != 2){
            return 0;
        }

        int result = 0;
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",friendAcceptRequest.getFriendId());
        queryWrapper.eq("friend_id",friendAcceptRequest.getUserId());
        queryWrapper.eq("is_delete",0);
        Friend friend1 = friendMapper.selectOne(queryWrapper);
        Friend friend2 = new Friend();

        if(friendAcceptRequest.getFriendStatus() == 1){
            friend1.setFriendStatus(1);
            friend1.setConfirmTime(new Date());

            friend2.setFriendId(friend1.getUserId());
            friend2.setUserId(friend1.getFriendId());
            friend2.setFriendStatus(1);
            friend2.setConfirmTime(new Date());

            int result1 = friendMapper.updateById(friend1);
            int result2 = friendMapper.insert(friend2);
            if(result1 == 1 && result2 == 1) result = 1;
        }else if(friendAcceptRequest.getFriendStatus() == 2){
            friend1.setFriendStatus(2);
            friend1.setIsDelete(1);

            result = friendMapper.updateById(friend1);
        }


        return result;
    }

    //逻辑删除
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteFriend(FriendRequest friendRequest) {
        Long id1 = friendMapper.getId(friendRequest.getFriendId(),friendRequest.getUserId());
        Long id2 = friendMapper.getId(friendRequest.getUserId(),friendRequest.getFriendId());

        Friend friend1 = new Friend();
        friend1.setFriendStatus(2);
        friend1.setIsDelete(1);
        friend1.setId(id1);
        int result1 = friendMapper.updateById(friend1);

        Friend friend2 = new Friend();
        friend2.setFriendStatus(2);
        friend2.setIsDelete(1);
        friend2.setId(id2);
        int result2 = friendMapper.updateById(friend2);

        if (result1 == 1 && result2 == 1) return 1;
        return 0;
    }


    @Override
    public List<Long> getFriendIds(Long userId) {
        List<Long> ids = friendMapper.getFriendIds(userId);
        return ids;
    }

    @Override
    public List<Long> getInviteFriendIds(Long id) {
        List<Long> ids = friendMapper.getInviteFriendIds(id);
        return ids;
    }

    @Override
    public List<Long> getNoFriendIds(Long userId) {
        long maxUserCount = userMapper.getMaxId();
        List<Long> noFriendIds = new ArrayList<>();
        List<Long> friendIds = friendMapper.getFriendIds(userId);
        for(long i = 1; i<= maxUserCount; i++){
            if(!friendIds.contains(i)){
                noFriendIds.add(i);
            }
        }
        return noFriendIds;
    }

    @Override
    public boolean isRequestSent(FriendRequest friendRequest) {
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",friendRequest.getUserId());
        queryWrapper.eq("friend_id",friendRequest.getFriendId());
        queryWrapper.eq("is_delete",0);
        Long count = this.count(queryWrapper);
        if(count>0){
            return true;
        }
        return false;
    }

    @Override
    public int getFriendNum(Long id) {
        QueryWrapper friendQueryWrapper = new QueryWrapper<>();
        friendQueryWrapper.eq("friend_id",id);
        friendQueryWrapper.eq("friend_status",0);
        friendQueryWrapper.eq("is_delete",0);
        int friendCount = friendMapper.selectCount(friendQueryWrapper).intValue();

        QueryWrapper teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.eq("user_id",id);
        teamQueryWrapper.eq("status",0);
        teamQueryWrapper.eq("is_delete",0);
        int teamCount = userTeamMapper.selectCount(teamQueryWrapper).intValue();

        int count = friendCount + teamCount;

        return count;
    }

}




