package com.pms.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.pms.pojo.Team;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 吴勇炼
* @description 针对表【team(队伍)】的数据库操作Mapper
* @createDate 2026-01-03 20:56:54
* @Entity com.pms.pojo.Team
*/
@Mapper
public interface TeamMapper extends BaseMapper<Team> {
    Long maxId();

    Integer getMaxNum(Long teamId);

    boolean deleteLogin(Long id);
}




