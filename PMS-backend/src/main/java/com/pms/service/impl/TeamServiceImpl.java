package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.mapper.UserTeamMapper;
import com.pms.pojo.Team;
import com.pms.pojo.User;
import com.pms.pojo.UserTeam;
import com.pms.pojo.enums.TeamStatusEnum;
import com.pms.pojo.requests.TeamJoinRequest;
import com.pms.pojo.requests.TeamQuitRequest;
import com.pms.pojo.requests.TeamUpdateRequest;
import com.pms.pojo.query.TeamQuery;
import com.pms.pojo.vo.TeamUserVO;
import com.pms.pojo.vo.UserVO;
import com.pms.service.TeamService;
import com.pms.mapper.TeamMapper;
import com.pms.service.UserService;
import com.pms.service.UserTeamService;
import com.pms.utils.AlgorithmUtils;
import com.pms.utils.GsonUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Pair;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
* @author 吴勇炼
* @description 针对表【team(队伍)】的数据库操作Service实现
* @createDate 2026-01-03 20:56:54
*/
@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team>
    implements TeamService{
    @Resource
    private UserService userService;
    @Resource
    private UserTeamService userTeamService;
    @Resource
    private TeamMapper teamMapper;
    @Resource
    private UserTeamMapper userTeamMapper;
    @Resource
    private RedissonClient redissonClient;
    //密码加密
    private static final String Salt = "root";
    // 分布式锁配置
    private static final String TEAM_CREATE_LOCK_PREFIX = "team_create_lock_"; // 锁key前缀
    private static final long LOCK_WAIT_TIME = 5; // 加锁最大等待时间（秒）
    private static final long LOCK_HOLD_TIME = 30; // 持有锁超时时间（秒）
    //添加队伍
    @Override
    @Transactional(rollbackFor = Exception.class)
    public long addTeam(Team team, User loginUser) {
        // 1. 请求参数是否为空？
        if (team == null) {
            throw new RuntimeException("队伍信息为空");
        }
        // 2. 是否登录，未登录不允许创建
        if (loginUser == null) {
            throw new RuntimeException("未登录");
        }
        final long userId = loginUser.getId();
        // 3. 校验信息
        //   1. 队伍人数 > 1 且 <= 20
        int maxNum = Optional.ofNullable(team.getMaxNum()).orElse(0);
        if (maxNum < 1 || maxNum > 20) {
            throw new RuntimeException("队伍人数不满足要求");
        }
        //   2. 队伍标题 <= 20
        String name = team.getName();
        if (StringUtils.isBlank(name) || name.length() > 20) {
            throw new RuntimeException("队伍标题不满足要求");
        }
        //   3. 描述 <= 512
        String description = team.getDescription();
        if (StringUtils.isNotBlank(description) && description.length() > 512) {
            throw new RuntimeException("队伍描述过长");
        }
        //   4. status 是否公开（int）不传默认为 0（公开）
        int status = Optional.ofNullable(team.getStatus()).orElse(0);
        TeamStatusEnum statusEnum = TeamStatusEnum.getEnumByValue(status);
        if (statusEnum == null) {
            throw new RuntimeException("队伍状态不满足要求");
        }
        //   5. 如果 status 是加密状态，一定要有密码，且密码 <= 32
        String password = team.getPassword();
        if (TeamStatusEnum.PUBLICSECRET.equals(statusEnum)) {
            if (StringUtils.isBlank(password) || password.length() > 32) {
                throw new RuntimeException( "密码设置不正确");
            }
        }
        // 6. 超时时间 > 当前时间
        Date expireTime = team.getExpireTime();
        if (new Date().after(expireTime)) {
            throw new RuntimeException("超时时间 > 当前时间");
        }
        // 7. 校验用户最多创建 5 个队伍
        String lockKey = TEAM_CREATE_LOCK_PREFIX + userId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 加锁：最多等5秒，持有30秒（自动过期避免死锁）
            boolean isLocked = lock.tryLock(LOCK_WAIT_TIME, LOCK_HOLD_TIME, TimeUnit.SECONDS);
            if (!isLocked) {
                throw new RuntimeException("创建队伍太频繁，请稍后再试");
            }

            // 3.1 校验用户已创建队伍数（加锁后串行执行，避免并发突破限制）
            QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("is_delete",0);
            long hasTeamNum = this.count(queryWrapper);
            if (hasTeamNum >= 5) {
                throw new RuntimeException("用户最多创建5个队伍");
            }

            // 3.2 插入队伍表（重置ID，绑定创建者ID）
            team.setUserId(userId);
            boolean saveResult = this.save(team);
            Long teamId = team.getId();
            if (!saveResult || teamId == null) {
                throw new RuntimeException("创建队伍失败：队伍信息插入失败");
            }

            // 3.3 插入用户-队伍关系表（创建者自动加入队伍）
            UserTeam userTeam = new UserTeam();
            userTeam.setUserId(userId);
            userTeam.setTeamId(teamId);
            userTeam.setStatus(1);
            userTeam.setJoinTime(new Date());
            boolean relationResult = userTeamService.save(userTeam);
            if (!relationResult) {
                throw new RuntimeException("创建队伍失败：用户队伍关系插入失败");
            }

        } catch (InterruptedException e) {
            // 处理加锁中断异常
            throw new RuntimeException("创建队伍失败：获取锁超时", e);
        } finally {
            // 最终释放锁：仅当前线程持有锁时才释放，避免误释放
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }

        // 返回创建的队伍ID
        return team.getId();
    }

    //展示队伍
    @Override
    public List<TeamUserVO> listTeams(TeamQuery teamQuery, boolean isAdmin,boolean isPrivate) {
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        // 组合查询条件
        if (teamQuery != null) {
            Long id = teamQuery.getId();
            if (id != null && id > 0) {
                queryWrapper.eq("id", id);
            }
            List<Long> idList = teamQuery.getIdList();
            if (CollectionUtils.isNotEmpty(idList)) {
                queryWrapper.in("id", idList);
            }
            String searchText = teamQuery.getSearchText();
            if (StringUtils.isNotBlank(searchText)) {
                queryWrapper.and(qw -> qw.like("name", searchText).or().like("description", searchText));
            }
            String name = teamQuery.getName();
            if (StringUtils.isNotBlank(name)) {
                queryWrapper.like("name", name);
            }
            String description = teamQuery.getDescription();
            if (StringUtils.isNotBlank(description)) {
                queryWrapper.like("description", description);
            }
            Integer maxNum = teamQuery.getMaxNum();
            // 查询最大人数相等的
            if (maxNum != null && maxNum > 0) {
                queryWrapper.eq("max_num", maxNum);
            }
            Long userId = teamQuery.getUserId();
            // 根据创建人来查询
            if (userId != null && userId > 0) {
                queryWrapper.eq("user_id", userId);
            }

            List<String> tags = teamQuery.getTags();
            //根据标签查
            if(tags != null){
                for(String tag:tags){
                    queryWrapper = queryWrapper.like("tags",tag );
                }
            }
            // 根据状态来查询
            if(!isPrivate){
                List<Long> statuses = new ArrayList<>();
                statuses.add(0L);
                statuses.add(2L);
                queryWrapper.in("status",statuses);
            }
        }
        // 不展示已过期的队伍
        // expireTime is null or expireTime > now()
        queryWrapper.and(qw -> qw.gt("expire_time", new Date()).or().isNull("expire_time"));
        queryWrapper.eq("is_delete",0);
        List<Team> teamList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(teamList)) {
            return new ArrayList<>();
        }
        List<TeamUserVO> teamUserVOList = new ArrayList<>();
        // 关联查询创建人的用户信息
        for (Team team : teamList) {
            Long userId = team.getUserId();
            if (userId == null) {
                continue;
            }
            User user = userService.getById(userId);
            TeamUserVO teamUserVO = new TeamUserVO();
            BeanUtils.copyProperties(team, teamUserVO);
            // 脱敏用户信息
            if (user != null) {
                UserVO userVO = new UserVO();
                BeanUtils.copyProperties(user, userVO);
                teamUserVO.setCreateUser(userVO);
            }
            teamUserVOList.add(teamUserVO);
        }
        return teamUserVOList;
    }

    //更新队伍数据
    @Override
    public boolean updateTeam(TeamUpdateRequest teamUpdateRequest, User loginUser) {
        if (teamUpdateRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        Long id = teamUpdateRequest.getId();
        if (id == null || id <= 0) {
            throw new RuntimeException("队伍id为空");
        }
        Team oldTeam = this.getById(id);
        if (oldTeam == null) {
            throw new RuntimeException("队伍不存在");
        }
        // 只有管理员或者队伍的创建者可以修改
        if (!oldTeam.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new RuntimeException("无权限");
        }
        TeamStatusEnum statusEnum = TeamStatusEnum.getEnumByValue(teamUpdateRequest.getStatus());
        if (statusEnum.equals(TeamStatusEnum.PUBLICSECRET)) {
            if (StringUtils.isBlank(teamUpdateRequest.getPassword())) {
                throw new RuntimeException("加密房间必须要设置密码");
            }
        }
        Team updateTeam = new Team();
        BeanUtils.copyProperties(teamUpdateRequest, updateTeam);
        return this.updateById(updateTeam);
    }

    //加入队伍
    @Override
    public boolean joinTeam(TeamJoinRequest teamJoinRequest, User loginUser) {
        if (teamJoinRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        Long teamId = teamJoinRequest.getTeamId();
        Team team = getTeamById(teamId);
        Date expireTime = team.getExpireTime();
        if (expireTime != null && expireTime.before(new Date())) {
            throw new RuntimeException("队伍已过期");
        }
        Integer status = team.getStatus();
        TeamStatusEnum teamStatusEnum = TeamStatusEnum.getEnumByValue(status);
        if (TeamStatusEnum.PRIVATE.equals(teamStatusEnum)) {
            throw new RuntimeException("禁止加入私有队伍");
        }
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+teamJoinRequest.getPassword()).getBytes());
        if (TeamStatusEnum.PUBLICSECRET.equals(teamStatusEnum)) {
            if (StringUtils.isBlank(encryptPassword) || !encryptPassword.equals(team.getPassword())) {
                throw new RuntimeException("密码错误");
            }
        }
        // 该用户已加入的队伍数量
        long userId = loginUser.getId();
        // 只有一个线程能获取到锁
        RLock lock = redissonClient.getLock("pms:join_team");
        try {
            // 抢到锁并执行
            while (true) {
                if (lock.tryLock(0, -1, TimeUnit.MILLISECONDS)) {
                    QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
                    userTeamQueryWrapper.eq("user_id", userId);
                    long hasJoinNum = userTeamService.count(userTeamQueryWrapper);
                    // 不能重复加入已加入的队伍
                    userTeamQueryWrapper = new QueryWrapper<>();
                    userTeamQueryWrapper.eq("user_id", userId);
                    userTeamQueryWrapper.eq("team_id", teamId);
                    userTeamQueryWrapper.eq("is_delete",0);
                    long hasUserJoinTeam = userTeamService.count(userTeamQueryWrapper);
                    if (hasUserJoinTeam > 0) {
                        throw new RuntimeException("用户已加入该队伍");
                    }
                    // 已加入队伍的人数
                    long teamHasJoinNum = this.countTeamUserByTeamId(teamId);
                    if (teamHasJoinNum >= team.getMaxNum()) {
                        throw new RuntimeException("队伍已满");
                    }
                    // 修改队伍信息
                    UserTeam userTeam = new UserTeam();
                    userTeam.setUserId(userId);
                    userTeam.setTeamId(teamId);
                    userTeam.setStatus(1);
                    userTeam.setJoinTime(new Date());
                    return userTeamService.save(userTeam);
                }
            }
        } catch (InterruptedException e) {
            log.error("doCacheRecommendUser error", e);
            return false;
        } finally {
            // 只能释放自己的锁
            if (lock.isHeldByCurrentThread()) {
                System.out.println("unLock: " + Thread.currentThread().getId());
                lock.unlock();
            }
        }
    }

    //退出队伍
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean quitTeam(TeamQuitRequest teamQuitRequest) {
        if (teamQuitRequest == null) {
            throw new RuntimeException("传入数据为空");
        }
        Long teamId = teamQuitRequest.getTeamId();
        Team team = getTeamById(teamId);
        long userId = teamQuitRequest.getUserId();
        UserTeam queryUserTeam = new UserTeam();
        queryUserTeam.setTeamId(teamId);
        queryUserTeam.setUserId(userId);
        QueryWrapper<UserTeam> queryWrapper = new QueryWrapper<>(queryUserTeam);
        long count = userTeamService.count(queryWrapper);
        if (count == 0) {
            throw new RuntimeException("未加入队伍");
        }
        long teamHasJoinNum = this.countTeamUserByTeamId(teamId);
        // 队伍只剩一人，解散
        if (teamHasJoinNum == 1) {
            // 删除队伍
            removeTeamById(teamId);
        } else {
            // 队伍还剩至少一人，是队长
            if (team.getUserId().equals(userId)) {
                // 把队伍转移给最早加入的用户
                // 1. 查询已加入队伍的所有用户和加入时间
                QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
                userTeamQueryWrapper.eq("team_id", teamId);
                userTeamQueryWrapper.eq("is_delete",0);
                userTeamQueryWrapper.last("order by id asc limit 2");
                List<UserTeam> userTeamList = userTeamService.list(userTeamQueryWrapper);
                if (CollectionUtils.isEmpty(userTeamList) || userTeamList.size() <= 1) {
                    throw new RuntimeException("系统内部异常");
                }
                UserTeam nextUserTeam = userTeamList.get(1);
                Long nextTeamLeaderId = nextUserTeam.getUserId();
                // 更新当前队伍的队长
                Team updateTeam = new Team();
                updateTeam.setId(teamId);
                updateTeam.setUserId(nextTeamLeaderId);
                boolean result = this.updateById(updateTeam);
                if (!result) {
                    throw new RuntimeException("更新队伍队长失败");
                }
            }
        }
        // 移除关系
        Long id = userTeamService.list(queryWrapper).get(0).getId();
        return removeUserTeamById(id);
    }

    //删除队伍
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTeam(long id, User loginUser) {
        // 校验队伍是否存在
        Team team = getTeamById(id);
        long teamId = team.getId();
        // 校验你是不是队伍的队长
        if (!team.getUserId().equals(loginUser.getId())) {
            throw new RuntimeException("无访问权限");
        }
        // 移除所有加入队伍的关联信息
        boolean result = removeUserTeamByTeamId(teamId);
        if (!result) {
            throw new RuntimeException("删除队伍关联信息失败");
        }
        // 删除队伍
        return removeTeamById(id);
    }

    //匹配和用户标签相近的队伍
    @Override
    public List<Team> matchTeams(Long num, User loginUser) {
        QueryWrapper<Team> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "tags");
        List<Long> statusIds = new ArrayList<>();
        statusIds.add(0L);
        statusIds.add(2L);
        queryWrapper.in("status",statusIds);
        queryWrapper.and(qw -> qw.gt("expire_time", new Date()).or().isNull("expire_time"));
        List<Team> teamList = this.list(queryWrapper);
        String tags = loginUser.getTags();
        List<String> tagList = GsonUtil.fromJsonToList(tags,String.class);

        // 用户列表的下标 => 相似度
        List<Pair<Team, Long>> list = new ArrayList<>();
        List<Long> joinIds = userTeamService.getJoinIds(loginUser.getId());
        // 依次计算所有用户和当前用户的相似度
        for (int i = 0; i < teamList.size(); i++) {
            Team team = teamList.get(i);
            String teamTags = team.getTags();
            if(joinIds.contains(team.getId())){
                continue;
            } else if(loginUser.getTags() == null || loginUser.getTags() == "[]"){
                list.add(new Pair<>(team, 0L));
                continue;
            } else if (StringUtils.isBlank(teamTags)){
                list.add(new Pair<>(team,Long.MAX_VALUE));
                continue;
            }
            List<String> userTagList = GsonUtil.fromJsonToList(teamTags,String.class);
            // 计算分数
            long distance = AlgorithmUtils.minDistance(tagList, userTagList);

            list.add(new Pair<>(team, distance));
        }
        // 按编辑距离由小到大排序
        List<Pair<Team, Long>> sortedUserPairList = list.stream()
                .sorted(Comparator.comparingLong(Pair::getValue))
                .collect(Collectors.toList());

        // 计算分页索引（num 视为页码，每页 5 条，num*5 作为结束索引）
        int totalSize = sortedUserPairList.size();
        if (num < 0 || totalSize < 1) {
            return new ArrayList<>();
        }
        while (num * 5 >= totalSize){
            while(totalSize%5!=0) totalSize++;
            num = ((num * 5) % totalSize)==0?0:((num * 5) % totalSize)/5;
        }
        int startIndex = (int) (num * 5);
        int endIndex = (int) ((num+1) * 5);
        endIndex = Math.min(endIndex, sortedUserPairList.size());
        List<Pair<Team, Long>> matchTeamPairList = sortedUserPairList.subList(startIndex, endIndex);

        // 原本顺序的 userId 列表
        List<Long> teamIdList = matchTeamPairList.stream().map(pair -> pair.getKey().getId()).collect(Collectors.toList());
        QueryWrapper<Team> teamQueryWrapper = new QueryWrapper<>();
        teamQueryWrapper.in("id", teamIdList);

        Map<Long, List<Team>> teamIdTeamListMap = this.list(teamQueryWrapper)
                .stream()
                .collect(Collectors.groupingBy(Team::getId));
        List<Team> finalTeamList = new ArrayList<>();
        for (Long userId : teamIdList) {
            finalTeamList.add(teamIdTeamListMap.get(userId).get(0));
        }
        return finalTeamList;
    }

    //邀请别人的时候展示
    @Override
    public List<Team> listInviteTeam(Long userId, Long acceptId) {
        List<Long> acceptJoinTeam = null;
        if(acceptId != null || acceptId.longValue() > 0L){
            acceptJoinTeam = userTeamService.getJoinIds(acceptId);
        }

        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        if(acceptJoinTeam != null && !acceptJoinTeam.isEmpty()){
            queryWrapper.notIn("id",acceptJoinTeam);
        }

        List<Team> teamList = this.list(queryWrapper);
        teamList.forEach(team -> team.setPassword(null));

        return teamList;
    }

    //同意加入队伍时候展示
    @Override
    public List<Team> listInviteTeamWait(Long userId) {
        List<Long> teamIds= userTeamMapper.getTeamInviteIds(userId);

        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id",teamIds);
        List<Team> teamList = this.list(queryWrapper);
        teamList.forEach(team -> team.setPassword(null));

        return teamList;
    }

    //超过最大人数
    @Override
    public boolean isOverMaxNum(Long teamId) {
        int maxNum = teamMapper.getMaxNum(teamId);
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("team_id",teamId);
        queryWrapper.eq("is_delete",0);
        int teamNum = (int) (userTeamMapper.selectCount(queryWrapper).longValue());

        if(maxNum>teamNum){
            return false;
        }

        return true;
    }

    //检验队伍密码
    @Override
    public boolean verifyPassword(TeamJoinRequest teamJoinRequest) {
        //检查是否存在账户
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+teamJoinRequest.getPassword()).getBytes());
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",teamJoinRequest.getTeamId());
        queryWrapper.eq("password",encryptPassword);
        Team team =  teamMapper.selectOne(queryWrapper);
        if(team != null){
            return true;
        }
        return false;
    }


    //根据id得到队伍
    private Team getTeamById(Long teamId) {
        if (teamId == null || teamId <= 0) {
            throw new RuntimeException("队伍id为空");
        }
        Team team = this.getById(teamId);
        if (team == null) {
            throw new RuntimeException("队伍不存在");
        }
        return team;
    }

    //根据id得到队伍的人数
    private long countTeamUserByTeamId(long teamId) {
        QueryWrapper<UserTeam> userTeamQueryWrapper = new QueryWrapper<>();
        userTeamQueryWrapper.eq("team_id", teamId);
        userTeamQueryWrapper.eq("is_delete",0);
        return userTeamService.count(userTeamQueryWrapper);
    }

    //逻辑删除队伍
    private boolean removeTeamById(Long id){
        boolean result = teamMapper.deleteLogin(id);
        return result;
    }

    //逻辑删除用户队伍
    private boolean removeUserTeamById(Long id){
        boolean result = userTeamMapper.deleteLogin(id);
        return result;
    }

    //逻辑删除用户队伍
    private boolean removeUserTeamByTeamId(Long teamId){
        boolean result = userTeamMapper.deleteLoginByTeamId(teamId);
        return result;
    }
}




