package com.pms.service;

import com.pms.pojo.Team;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.User;
import com.pms.pojo.requests.TeamJoinRequest;
import com.pms.pojo.requests.TeamQuitRequest;
import com.pms.pojo.requests.TeamUpdateRequest;
import com.pms.pojo.query.TeamQuery;
import com.pms.pojo.vo.TeamUserVO;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【team(队伍)】的数据库操作Service
* @createDate 2026-01-03 20:56:54
*/
public interface TeamService extends IService<Team> {
    long addTeam(Team team, User loginUser);

    List<TeamUserVO> listTeams(TeamQuery teamQuery, boolean isAdmin,boolean isPrivate);

    boolean updateTeam(TeamUpdateRequest teamUpdateRequest, User loginUser);

    boolean joinTeam(TeamJoinRequest teamJoinRequest, User loginUser);

    boolean quitTeam(TeamQuitRequest teamQuitRequest);

    boolean deleteTeam(long id, User loginUser);

    List<Team> matchTeams(Long num, User loginUser);

    List<Team> listInviteTeam(Long userId, Long acceptId);

    boolean isOverMaxNum(Long teamId);

    boolean verifyPassword(TeamJoinRequest teamJoinRequest);

    List<Team> listInviteTeamWait(Long userId);
}
