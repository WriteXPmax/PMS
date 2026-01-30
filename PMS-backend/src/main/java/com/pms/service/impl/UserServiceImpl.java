package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.pojo.User;
import com.pms.pojo.query.UserQuery;
import com.pms.service.FriendService;
import com.pms.service.UserService;
import com.pms.mapper.UserMapper;
import com.pms.utils.AlgorithmUtils;
import com.pms.utils.GsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
* @author 吴勇炼
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-12-22 16:21:24
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{
    @Resource
    private UserMapper userMapper;
    @Resource
    private FriendService friendService;
    //密码加密
    private static final String Salt = "root";
    private static final String USER_LOGIN_STATE = "userLoginState";
    //管理员权限
    int ADMIN_ROLE = 1;

    //注册
    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        //检验三个参数是否为空
        if(StringUtils.isAllBlank(userAccount,userPassword,checkPassword)){
            return -1;
        }
        //检验账户是否小于4
        if(userAccount.length() < 4){
            return -1;
        }
        //检验密码是否小于8
        if(userPassword.length() < 8 || checkPassword.length() < 8){
            return -1;
        }
        // 账户不能包含特殊字符
        String validPattern = "[~!@#%^&*()+=\\[\\]{};:'\\\\|,.<>/?¥——【】；：“”。、？]";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            return -1;
        }
        //查看密码和监测密码是否相同
        if(!userPassword.equals(checkPassword)){
            return -1;
        }
        //是否有重复的
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account",userAccount);
        long count = this.count(queryWrapper);
        if(count > 0){
            return -1;
        }
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+userPassword).getBytes());
        //插入数据
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setAvatarUrl(userAccount);
        user.setAvatarUrl("https://www.codefather.cn/_next/image?url=%2Fimages%2Flogo.png&w=256&q=75");
        user.setTags("[]");
        boolean saveResult = this.save(user);
        if(!saveResult) return -1;
        return user.getId();
    }

    //登录
    @Override
    public User doLogic(String userAccount, String userPassword, HttpServletRequest request) {
        //检验三个参数是否为空
        if(StringUtils.isAllBlank(userAccount,userPassword)){
            return null;
        }
        //检验账户是否小于4
        if(userAccount.length() < 4){
            return null;
        }
        //检验密码是否小于8
        if(userPassword.length() < 8){
            return null;
        }
        // 账户不能包含特殊字符
        String validPattern = "[~!@#%^&*()+=\\[\\]{};:'\\\\|,.<>/?¥——【】；：“”。、？]";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            return null;
        }
        //检查是否存在账户
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+userPassword).getBytes());
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account",userAccount);
        queryWrapper.eq("user_password",encryptPassword);
        User user = userMapper.selectOne(queryWrapper);
        if(user == null){
            log.info("user login failed,userAccount cannot match userPassword");
            return null;
        }

        //数据脱敏
        User clearUser = getSafetyUser(user);
        //记录用户登录状态
        request.getSession().setAttribute(USER_LOGIN_STATE,user);

        return clearUser;
    }

    //退出登录
    @Override
    public int userLogout(HttpServletRequest request) {
        // 移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return 1;
    }

    //搜索标签
    @Override
    public List<User> searchUser(UserQuery userQuery) {
        if(userQuery == null){
            throw new RuntimeException("参数为空");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        List<String> tags = userQuery.getTags();
        String searchText = userQuery.getSearchText();
        if (StringUtils.isNotBlank(searchText)) {
            queryWrapper.like("username", searchText);
        }
        if(tags != null){
            for(String tag:tags){
                queryWrapper = queryWrapper.like("tags",tag );
            }
        }
        List<Long> idList = userQuery.getIdList();
        if (CollectionUtils.isNotEmpty(idList)) {
            queryWrapper.in("id", idList);
        }
        queryWrapper.notIn("id",new ArrayList<>().add(1));
        List<User> userList = userMapper.selectList(queryWrapper);

        return userList.stream().map(this::getSafetyUser).collect(Collectors.toList());
    }

    //更新用户
    @Override
    public int updateUser(User user,User loginUser) {
        long userId = user.getId();
        if (userId <= 0) {
            throw new RuntimeException("no user");
        }
        // 如果是管理员，允许更新任意用户
        // 如果不是管理员，只允许更新当前（自己的）信息
        if (!isAdmin(loginUser) && userId != loginUser.getId()) {
            throw new RuntimeException("");
        }
        User oldUser = userMapper.selectById(userId);
        if (oldUser == null) {
            throw new RuntimeException("data no exit");
        }
        if(oldUser.getUserRole() == 1){
            user.setUserRole(1);
        }
        return userMapper.updateById(user);
    }

    @Override
    public boolean checkPassword(Long id, String password) {
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",id);
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+password).getBytes());
        queryWrapper.eq("user_password",encryptPassword);
        long count = this.count(queryWrapper);

        if(count > 0){
            return true;
        }

        return false;
    }

    //用户批量脱敏
    @Override
    public User getLoginUser(HttpServletRequest request) {
        if(request == null) return null;

        User user = (User) request.getSession().getAttribute(USER_LOGIN_STATE);
        if(user == null) return null;

        return user;
    }

    @Override
    public boolean isAdmin(HttpServletRequest request) {
        // 仅管理员可查询
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        return user != null && user.getUserRole() == ADMIN_ROLE;
    }

    @Override
    public boolean isAdmin(User loginUser) {
        return loginUser != null && loginUser.getUserRole() == ADMIN_ROLE;
    }

    //匹配用户
    @Override
    public List<User> matchUsers(long num, User loginUser) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "tags");
        List<User> userList = this.list(queryWrapper);
        String tags = loginUser.getTags();
        List<String> tagList = GsonUtil.fromJsonToList(tags,String.class);
        List<Long> friendIds = friendService.getFriendIds(loginUser.getId());
        // 用户列表的下标 => 相似度
        List<Pair<User, Long>> list = new ArrayList<>();
        // 依次计算所有用户和当前用户的相似度
        for (int i = 0; i < userList.size(); i++) {
            User user = userList.get(i);
            String userTags = user.getTags();
            if(friendIds.contains(user.getId())) continue;
            // 无标签或者为当前用户自己
            if (user.getId().equals(loginUser.getId())
                    || user.getId().equals(1L)) {
                continue;
            }else if(loginUser.getTags() == null || loginUser.getTags() == "[]"){
                list.add(new Pair<>(user, 0L));
                continue;
            } else if (StringUtils.isBlank(userTags)){
                list.add(new Pair<>(user,Long.MAX_VALUE));
                continue;
            }
            List<String> userTagList = GsonUtil.fromJsonToList(userTags,String.class);
            // 计算分数
            long distance = AlgorithmUtils.minDistance(tagList, userTagList);

            list.add(new Pair<>(user, distance));
        }
        // 按编辑距离由小到大排序
        List<Pair<User, Long>> sortedUserPairList = list.stream()
                .sorted(Comparator.comparingLong(Pair::getValue))
                .collect(Collectors.toList());

        if (num < 0) {
            return new ArrayList<>();
        }
        // 计算分页索引（num 视为页码，每页 5 条，num*5 作为结束索引）
        int totalSize = sortedUserPairList.size();
        while (num * 5 >= totalSize){
            while(totalSize%5!=0) totalSize++;
            num = ((num * 5) % totalSize)==0?0:((num * 5) % totalSize)/5;
        }
        int startIndex = (int) (num * 5);
        int endIndex = (int) ((num+1) * 5);
        endIndex = Math.min(endIndex, sortedUserPairList.size());
        List<Pair<User, Long>> matchUserPairList = sortedUserPairList.subList(startIndex, endIndex);

        // 原本顺序的 userId 列表
        List<Long> userIdList = matchUserPairList.stream().map(pair -> pair.getKey().getId()).collect(Collectors.toList());
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("id", userIdList);

        Map<Long, List<User>> userIdUserListMap = this.list(userQueryWrapper)
                .stream()
                .map(user -> getSafetyUser(user))
                .collect(Collectors.groupingBy(User::getId));
        List<User> finalUserList = new ArrayList<>();
        for (Long userId : userIdList) {
            finalUserList.add(userIdUserListMap.get(userId).get(0));
        }
        return finalUserList;
    }

    //获取朋友
    @Override
    public List<User> getFriends(User loginUser) {
        List<User> list = null;

        List<Long> friendIds = friendService.getFriendIds(loginUser.getId());
        if(friendIds != null && friendIds.size() > 0){
            QueryWrapper queryWrapper = new QueryWrapper<>();
            queryWrapper.select("id","username","avatar_url");
            queryWrapper.in("id", friendIds);
            list = this.list(queryWrapper);
        }

        return list;
    }


    @Override
    public List<User> getInviteFriends(User loginUser) {
        List<User> list = null;

        List<Long> friendIds = friendService.getInviteFriendIds(loginUser.getId());
        if(friendIds != null && friendIds.size() > 0){
            QueryWrapper queryWrapper = new QueryWrapper<>();
            queryWrapper.select("id","username","avatar_url");
            queryWrapper.in("id", friendIds);
            list = this.list(queryWrapper);
        }

        return list;
    }

    //用于批量用户脱敏
    @Override
    public List<User> getSafeUsers(List<User> users) {
        List<User> safeUsers = new ArrayList<>();
        for(User user:users){
            User safeUser = getSafetyUser(user);
            safeUsers.add(safeUser);
        }

        return safeUsers;
    }

    //用于用户脱敏
    public User getSafetyUser(User originUser){
        if(originUser == null) return null;
        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUsername(originUser.getUsername());
        safetyUser.setUserAccount(originUser.getUserAccount());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setUserStatus(originUser.getUserStatus());
        safetyUser.setCreateTime(originUser.getCreateTime());
        safetyUser.setTags(originUser.getTags());
        return safetyUser;
    }
}




