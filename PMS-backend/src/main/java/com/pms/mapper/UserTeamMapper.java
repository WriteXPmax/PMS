package com.pms.mapper;

import com.pms.pojo.UserTeam;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.pojo.vo.TeamCount;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【user_team(用户队伍关系)】的数据库操作Mapper
* @createDate 2026-01-06 17:51:50
* @Entity com.pms.pojo.UserTeam
*/
public interface UserTeamMapper extends BaseMapper<UserTeam> {
    List<TeamCount> getTeamTotalUserCount();

    List<Long> getTeamJoinIds(Long userId);

    boolean deleteLogin(Long id);

    boolean deleteLoginByTeamId(Long teamId);

    List<Long> getTeamInviteIds(Long userId);

    List<Long> getIdsByTeam(Long teamId);
}




