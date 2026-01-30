package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.mapper.TeamMapper;
import com.pms.pojo.UserTeam;
import com.pms.pojo.requests.InviteTeamRequest;
import com.pms.pojo.requests.TeamAcceptRequest;
import com.pms.pojo.vo.TeamCount;
import com.pms.service.UserTeamService;
import com.pms.mapper.UserTeamMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【user_team(用户队伍关系)】的数据库操作Service实现
* @createDate 2026-01-06 17:51:50
*/
@Service
public class UserTeamServiceImpl extends ServiceImpl<UserTeamMapper, UserTeam>
    implements UserTeamService{
    @Resource
    private UserTeamMapper userTeamMapper;
    @Resource
    private TeamMapper teamMapper;

    @Override
    public List<TeamCount> getTeamTotalUserCount() {
        List<TeamCount> list = userTeamMapper.getTeamTotalUserCount();
        return list;
    }

    @Override
    public List<Long> getJoinIds(Long userId) {
        List<Long> ids = userTeamMapper.getTeamJoinIds(userId);
        return ids;
    }

    @Override
    public List<Long> getNoJoinIds(Long userId) {
        long maxTeamCount = teamMapper.maxId();
        List<Long> noJoinIds = new ArrayList<>();
        List<Long> joinIds = userTeamMapper.getTeamJoinIds(userId);
        for(long i = 1; i<= maxTeamCount; i++){
            if(!joinIds.contains(i)){
                noJoinIds.add(i);
            }
        }
        return noJoinIds;
    }

    //检验是否重复邀请
    @Override
    public boolean isRequestSent(InviteTeamRequest inviteTeamRequest) {
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", inviteTeamRequest.getUserId());
        queryWrapper.eq("team_id", inviteTeamRequest.getTeamId());
        queryWrapper.eq("is_delete",0);
        Long count = this.count(queryWrapper);
        if(count>0){
            return true;
        }
        return false;
    }

    @Override
    public int acceptTeam(TeamAcceptRequest teamAcceptRequest) {
        if(teamAcceptRequest.getStatus() != 1 && teamAcceptRequest.getStatus() != 2){
            return 0;
        }

        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("team_id",teamAcceptRequest.getTeamId());
        queryWrapper.eq("user_id",teamAcceptRequest.getUserId());
        queryWrapper.eq("is_delete",0);
        UserTeam userTeam = userTeamMapper.selectOne(queryWrapper);

        if(teamAcceptRequest.getStatus() == 1){
            userTeam.setStatus(1);
            userTeam.setJoinTime(new Date());
        }else if(teamAcceptRequest.getStatus() == 2){
            userTeam.setStatus(2);
            userTeam.setIsDelete(1);
        }

        int result = userTeamMapper.updateById(userTeam);

        return result;
    }

    @Override
    public List<Long> getIdsByTeam(Long teamId) {
        List<Long> ids = userTeamMapper.getIdsByTeam(teamId);

        return ids;
    }

}




