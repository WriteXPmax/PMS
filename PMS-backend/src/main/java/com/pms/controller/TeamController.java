package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pms.pojo.Team;
import com.pms.pojo.User;
import com.pms.pojo.UserTeam;
import com.pms.pojo.enums.TeamStatusEnum;
import com.pms.pojo.requests.InviteTeamRequest;
import com.pms.pojo.requests.*;
import com.pms.pojo.query.TeamQuery;
import com.pms.pojo.vo.TeamUserVO;
import com.pms.service.TeamService;
import com.pms.service.UserService;
import com.pms.service.UserTeamService;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.xml.crypto.Data;
import java.util.List;

@RestController
@RequestMapping("team")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class TeamController {
    @Resource
    private TeamService teamService;
    @Resource
    private UserService userService;
    @Resource
    private UserTeamService userTeamService;

    @GetMapping("get")
    public Result<Team> getTeamById(long id) {
        if (id <= 0) {
            throw new RuntimeException("前端没传数据");
        }
        Team team = teamService.getById(id);
        return Result.ok(team);
    }

    @PostMapping("add")
    public Result<Long> addTeam(@RequestBody TeamAddRequest teamAddRequest, HttpServletRequest request) {
        if (teamAddRequest == null) {
            throw new RuntimeException("前端没传数据");
        }
        User loginUser = userService.getLoginUser(request);
        Team team = new Team();
        BeanUtils.copyProperties(teamAddRequest, team);
        long teamId = teamService.addTeam(team, loginUser);
        return Result.ok(teamId);
    }

    @GetMapping("search")
    public Result<List<TeamUserVO>> listTeams(TeamQuery teamQuery, HttpServletRequest request) {
        if (teamQuery == null) {
            throw new RuntimeException("传入数据为空");
        }
        boolean isAdmin = userService.isAdmin(request);
        User loginUser = userService.getLoginUser(request);
        List<Long> noJoinIds = userTeamService.getNoJoinIds(loginUser.getId());
        teamQuery.setIdList(noJoinIds);
        // 查询队伍列表
        List<TeamUserVO> data = teamService.listTeams(teamQuery, isAdmin,false);
        return Result.ok(data);
    }

    @PostMapping("update")
    public Result<Boolean> updateTeam(@RequestBody TeamUpdateRequest teamUpdateRequest, HttpServletRequest request) {
        if (teamUpdateRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = teamService.updateTeam(teamUpdateRequest, loginUser);
        if (!result) {
            throw new RuntimeException("更新失败");
        }
        return Result.ok(true);
    }

    @PostMapping("delete")
    public Result<Boolean> deleteTeam(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new RuntimeException("传入数据为空");
        }
        long id = deleteRequest.getId();
        User loginUser = userService.getLoginUser(request);
        boolean result = teamService.deleteTeam(id, loginUser);
        if (!result) {
            throw new RuntimeException("删除失败");
        }
        return Result.ok(true);
    }

    @GetMapping("match")
    public Result<List<Team>> matchTeams(HttpServletRequest request, Long num){
        User loginUser = userService.getLoginUser(request);
        List<Team> data = teamService.matchTeams(num,loginUser);
        System.out.println(data);
        return Result.ok(data);
    }

    @PostMapping("join")
    public Result<Boolean> joinTeam(@RequestBody TeamJoinRequest teamJoinRequest, HttpServletRequest request) {
        if (teamJoinRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        System.out.println(teamJoinRequest);
        TeamStatusEnum statusEnum = TeamStatusEnum.getEnumByValue(teamJoinRequest.getStatus());
        if (statusEnum.equals(TeamStatusEnum.PUBLICSECRET)) {
            if(!teamService.verifyPassword(teamJoinRequest)){
                return Result.build(null,ResultCodeEnum.PASSWORD_ERROR_TEAM);
            }
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = teamService.joinTeam(teamJoinRequest, loginUser);
        return Result.ok(result);
    }

    @PostMapping("quit")
    public Result<Boolean> quitTeam(@RequestBody TeamQuitRequest teamQuitRequest) {
        if (teamQuitRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        boolean result = teamService.quitTeam(teamQuitRequest);
        return Result.ok(result);
    }

    @GetMapping("/list/create")
    public Result<List<TeamUserVO>> listCreateTeams(TeamQuery teamQuery, HttpServletRequest request) {
        if (teamQuery == null) {
            throw new RuntimeException("传入数据为空");
        }
        User loginUser = userService.getLoginUser(request);
        teamQuery.setUserId(loginUser.getId());
        List<TeamUserVO> teamList = teamService.listTeams(teamQuery, false,true);
        return Result.ok(teamList);
    }

    @GetMapping("/list/join")
    public Result<List<TeamUserVO>> listJoinTeams(TeamQuery teamQuery, HttpServletRequest request) {
        if (teamQuery == null) {
            throw new RuntimeException("传入数据为空");
        }
        User loginUser = userService.getLoginUser(request);
        List<Long> idList = userTeamService.getJoinIds(loginUser.getId());
        teamQuery.setIdList(idList);
        List<TeamUserVO> teamList = teamService.listTeams(teamQuery, false,true);
        System.out.println(teamList);
        return Result.ok(teamList);
    }

    //给前端看加入队伍的id
    @GetMapping("list/join/id")
    public Result<List<Long>> listJoinIds(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        List<Long> idList = userTeamService.getJoinIds(loginUser.getId());

        return Result.ok(idList);
    }

    @GetMapping("list/invite")
    public Result<List<Team>> listInviteTeam(Long acceptId, HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);

        List<Team> data = teamService.listInviteTeam(loginUser.getId(),acceptId);

        return Result.ok(data);
    }

    @GetMapping("list/invite/wait")
    public Result<List<Team>> listInviteWaitTeam(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);

        List<Team> data = teamService.listInviteTeamWait(loginUser.getId());

        return Result.ok(data);
    }

    @GetMapping("list/user")
    public Result<List<User>> listTeamUser(Long teamId){
        if(teamId<=0L){
            new RuntimeException("没有这个队伍");
        }
        List<Long> ids = userTeamService.getIdsByTeam(teamId);

        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id","username");
        queryWrapper.in("id",ids);
        List<User> data = userService.list(queryWrapper);

        return Result.ok(data);
    }

    @PostMapping("invite")
    public Result inviteTeam(@RequestBody InviteTeamRequest inviteTeamRequest){
        UserTeam userTeam = new UserTeam();
        userTeam.setUserId(inviteTeamRequest.getUserId());
        userTeam.setTeamId(inviteTeamRequest.getTeamId());
        userTeam.setStatus(0);
        //是否超过最大人数
        if(teamService.isOverMaxNum(inviteTeamRequest.getTeamId())){
            return Result.build(null,ResultCodeEnum.OVER_MAX_NUM);
        }
        //重复邀请
        if(userTeamService.isRequestSent(inviteTeamRequest)){
            return Result.build(null, ResultCodeEnum.TEAM_REQUEST_SENT);
        }

        boolean data = userTeamService.save(userTeam);

        return Result.ok(data);
    }

    @PostMapping("accept")
    public Result acceptTeamUser(@RequestBody TeamAcceptRequest teamAcceptRequest){
        if(teamAcceptRequest == null){
            new RuntimeException("数据为空");
        }

        int data = userTeamService.acceptTeam(teamAcceptRequest);

        return Result.ok(data);
    }

    @PostMapping("update/tags")
    public Result updateTags(@RequestBody TeamTagUpdateRequest userTagUpdateRequest, HttpServletRequest request){
        long teamId = userTagUpdateRequest.getId();
        if (teamId <= 0) {
            throw new RuntimeException("no team");
        }
        User loginUser = userService.getLoginUser(request);
        Team team = teamService.getOne(new QueryWrapper<Team>().eq("id",teamId));
        if (team == null) {
            throw new RuntimeException("没有这个队伍");
        }
        if(!loginUser.getId().equals(team.getUserId())){
            throw new RuntimeException("不是队长不可以更新");
        }

        team.setTags(userTagUpdateRequest.getTags());
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",teamId);
        boolean data = teamService.update(team,queryWrapper);

        return Result.ok(data);
    }
}
