package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pms.pojo.Tag;
import com.pms.pojo.User;
import com.pms.pojo.requests.UpdatePasswordRequest;
import com.pms.pojo.requests.UserAddTagRequest;
import com.pms.pojo.requests.UserRegisterRequest;
import com.pms.pojo.query.UserQuery;
import com.pms.pojo.requests.UserTagUpdateRequest;
import com.pms.service.FriendService;
import com.pms.service.TagService;
import com.pms.service.UserService;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("user")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class UserController {
    @Resource
    private UserService userService;
    @Resource
    private FriendService friendService;
    @Resource
    private TagService tagService;

    @Value("${upload.avatar-path}")
    private String avatarPath;

    //密码加密
    private static final String Salt = "root";


    @PostMapping("register")
    public Result userRegister(@RequestBody UserRegisterRequest registerRequest){
        if(registerRequest == null ) return null;

        String userAccount = registerRequest.getUserAccount();
        String userPassword = registerRequest.getUserPassword();
        String checkPassWord = registerRequest.getCheckPassword();
        if(StringUtils.isAllBlank(userAccount,userPassword,checkPassWord)){
            return Result.build(null,ResultCodeEnum.PARAMS_ERROR);
        }
        Long data = userService.userRegister(userAccount,userPassword,checkPassWord);
        return Result.ok(data);
    }


    @PostMapping("login")
    public Result userDoLogin(@RequestBody UserRegisterRequest registerRequest, HttpServletRequest request){
        if(registerRequest == null ) return Result.build(null, ResultCodeEnum.PARAMS_ERROR);

        String userAccount = registerRequest.getUserAccount();
        String userPassword = registerRequest.getUserPassword();
        if(StringUtils.isAllBlank(userAccount,userPassword)) return Result.build(null, ResultCodeEnum.PARAMS_ERROR);

        User data = userService.doLogic(userAccount,userPassword,request);
        if (data == null) return Result.build(null, ResultCodeEnum.PARAMS_ERROR);
        return Result.ok(data);
    }

    @PostMapping("logout")
    public Result userLogout(HttpServletRequest request) {
        if (request == null) {
            throw new RuntimeException("no cookie");
        }
        int result = userService.userLogout(request);
        return Result.ok(result);
    }

    @GetMapping("current")
    public Result getCurrentUser(HttpServletRequest request) {
        User currentUser = userService.getLoginUser(request);
        if (currentUser == null) {
            throw new RuntimeException("no user");
        }
        long userId = currentUser.getId();
        User user = userService.getById(userId);
        User safetyUser = userService.getSafetyUser(user);
        return Result.ok(safetyUser);
    }

    @GetMapping("admin")
    public Result isAdmin(HttpServletRequest request){
        boolean data = userService.isAdmin(request);
        if(!data){
            return Result.build(null,ResultCodeEnum.NOTLOGIN);
        }

        return Result.ok(data);
    }

    @PostMapping("update")
    public Result updateUser(@RequestBody User user, HttpServletRequest request) {
        // 校验参数是否为空
        if (user == null) {
            throw new RuntimeException("no user");
        }
        User loginUser = userService.getLoginUser(request);
        int result = userService.updateUser(user, loginUser);
        return Result.ok(result);
    }

    @PostMapping("update/password")
    public Result updateUserPassword(@RequestBody UpdatePasswordRequest updatePasswordRequest,HttpServletRequest request){
        long userId = updatePasswordRequest.getId();
        if (userId <= 0) {
            throw new RuntimeException("no user");
        }
        User loginUser = userService.getLoginUser(request);
        // 如果是管理员，允许更新任意用户
        // 如果不是管理员，只允许更新当前（自己的）信息
        if (!userService.isAdmin(loginUser) && userId != loginUser.getId()) {
            throw new RuntimeException("");
        }
        User oldUser = userService.getOne(new QueryWrapper<User>().eq("id",userId));
        if (oldUser == null) {
            throw new RuntimeException("没有用户登录");
        }
        //检查旧密码是不是对的
        if(!userService.checkPassword(userId,updatePasswordRequest.getOldPassword())){
            return Result.build(null,ResultCodeEnum.PASSWORDERROR);
        }

        User user = new User();
        user.setId(updatePasswordRequest.getId());
        String encryptPassword = DigestUtils.md5DigestAsHex((Salt+updatePasswordRequest.getNewPassword()).getBytes());
        user.setUserPassword(encryptPassword);
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",userId);
        boolean data = userService.update(user,queryWrapper);

        return Result.ok(data);
    }

    @PostMapping("delete")
    public boolean deleteUser(@RequestBody long id){
        if(id<=0) return false;

        return userService.removeById(id);
    }

    @GetMapping("search")
    public Result<List<User>> searchUsersByTags(UserQuery userQuery,HttpServletRequest request){
        if(userQuery == null){
            throw new RuntimeException("参数为空");
        }
        User loginUser = userService.getLoginUser(request);
        List<Long> ids = friendService.getNoFriendIds(loginUser.getId());
        userQuery.setIdList(ids);
        List<User> userList = userService.searchUser(userQuery);
        return Result.ok(userList);
    }

    @GetMapping("match")
    public Result<List<User>> matchUsers(HttpServletRequest request, Long num){
        User loginUser = userService.getLoginUser(request);
        List<User> data = userService.matchUsers(num,loginUser);
        List<User> safeData = userService.getSafeUsers(data);

        return Result.ok(safeData);
    }

    //展示自己的朋友
    @GetMapping("friends")
    public Result<List<User>> getFriends(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        List<User> data = userService.getFriends(loginUser);

        return Result.ok(data);
    }

    //展示邀请的信息
    @GetMapping("friends/invite")
    public Result getInviteFriends(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);

        List<User> data = userService.getInviteFriends(loginUser);

        return Result.ok(data);
    }

    @PostMapping("update/tags")
    public Result updateTags(@RequestBody UserTagUpdateRequest userTagUpdateRequest, HttpServletRequest request){
        long userId = userTagUpdateRequest.getId();
        if (userId <= 0) {
            throw new RuntimeException("no user");
        }
        User loginUser = userService.getLoginUser(request);
        // 如果是管理员，允许更新任意用户
        // 如果不是管理员，只允许更新当前（自己的）信息
        if (!userService.isAdmin(loginUser) && userId != loginUser.getId()) {
            throw new RuntimeException("");
        }
        User oldUser = userService.getOne(new QueryWrapper<User>().eq("id",userId));
        if (oldUser == null) {
            throw new RuntimeException("没有用户登录");
        }
        User user = new User();
        user.setId(userTagUpdateRequest.getId());
        user.setTags(userTagUpdateRequest.getTags());
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",userId);
        boolean data = userService.update(user,queryWrapper);

        return Result.ok(data);
    }

    @PostMapping("avatar/upload")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file,HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        long userId = loginUser.getId();
        if (!userService.isAdmin(loginUser) && userId != loginUser.getId()) {
            throw new RuntimeException("");
        }
        User oldUser = userService.getOne(new QueryWrapper<User>().eq("id",userId));
        if (oldUser == null) {
            throw new RuntimeException("没有用户登录");
        }
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            new RuntimeException("图片为空");
        }

        // 2. 校验是否为图片文件
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            new RuntimeException("不是图片");
        }

        try {
            // 3. 生成唯一文件名（避免重复）
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFileName = "avatar_" + UUID.randomUUID() + suffix;

            // 4. 创建头像存储目录（不存在则自动创建）
            File avatarDir = new File(avatarPath);
            if (!avatarDir.exists()) {
                avatarDir.mkdirs(); // 递归创建目录
            }

            // 5. 保存头像文件到本地目录
            File destFile = new File(avatarPath + newFileName);
            file.transferTo(destFile);

            // 6. 拼接头像访问URL（前端可直接访问）
            String avatarUrl = "http://localhost:8080/pms/avatar/" + newFileName;

            User user = new User();
            user.setId(userId);
            user.setAvatarUrl(avatarUrl);
            QueryWrapper queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id",userId);
            boolean data = userService.update(user,queryWrapper);

            return Result.ok(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("add/tag")
    public Result addTag(@RequestBody UserAddTagRequest userAddTagRequest){
        Tag tag = new Tag();
        tag.setTagName(userAddTagRequest.getTagName());
        tag.setTypeId(9L);

        int data = tagService.addTag(tag);
        return Result.ok(data);
    }

}
