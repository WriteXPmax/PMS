package com.pms.service;

import com.pms.pojo.UserTeam;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.requests.InviteTeamRequest;
import com.pms.pojo.requests.TeamAcceptRequest;
import com.pms.pojo.vo.TeamCount;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【user_team(用户队伍关系)】的数据库操作Service
* @createDate 2026-01-06 17:51:50
*/
public interface UserTeamService extends IService<UserTeam> {
    List<TeamCount> getTeamTotalUserCount();

    List<Long> getJoinIds(Long userId);

    List<Long> getNoJoinIds(Long userId);

    boolean isRequestSent(InviteTeamRequest inviteTeamRequest);

    int acceptTeam(TeamAcceptRequest teamAcceptRequest);

    List<Long> getIdsByTeam(Long teamId);
}
