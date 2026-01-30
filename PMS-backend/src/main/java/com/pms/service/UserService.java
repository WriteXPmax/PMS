package com.pms.service;

import com.pms.pojo.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.query.UserQuery;
import com.pms.pojo.requests.UpdatePasswordRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2025-12-22 16:21:24
*/
public interface UserService extends IService<User> {
    long userRegister(String userAccount,String userPassword,String checkPassword);

    User doLogic(String userAccount, String userPassword, HttpServletRequest request);

    int userLogout(HttpServletRequest request);

    public User getSafetyUser(User originUser);

    List<User> searchUser(UserQuery userQuery);

    int updateUser(User user,User loginUser);

    boolean checkPassword(Long id,String password);

    User getLoginUser(HttpServletRequest request);

    boolean isAdmin(HttpServletRequest request);

    boolean isAdmin(User loginUser);

    List<User> matchUsers(long num, User loginUser);

    List<User> getSafeUsers(List<User> data);

    List<User> getFriends(User loginUser);

    List<User> getInviteFriends(User loginUser);
}
