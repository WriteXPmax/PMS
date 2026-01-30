package com.pms.controller;

import com.pms.pojo.Friend;
import com.pms.pojo.User;
import com.pms.pojo.requests.FriendAcceptRequest;
import com.pms.pojo.requests.FriendRequest;
import com.pms.service.FriendService;
import com.pms.service.UserService;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("friend")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class FriendController {
    @Resource
    private FriendService friendService;
    @Resource
    private UserService userService;

    @GetMapping("list/accept")
    public Result<List<Friend>> listWaitAcceptFriends(Long userId){
        List<Friend> data = friendService.getWaitAcceptFriends(userId);
        return Result.ok(data);
    }

    @PostMapping("add")
    public Result addFriend(@RequestBody FriendRequest friendRequest){
        if(friendRequest == null){
            new RuntimeException("数据为空");
        }
        if(friendRequest.getFriendId() == friendRequest.getUserId()){
            new RuntimeException("不可以加自己");
        }
        if(friendService.isRequestSent(friendRequest)){
            return Result.build(null,ResultCodeEnum.FRIEND_REQUEST_SENT);
        }


        int data = friendService.addFriend(friendRequest);
        return Result.ok(data);
    }

    @PostMapping("accept")
    public Result acceptFriend(@RequestBody FriendAcceptRequest friendAcceptRequest){
        if(friendAcceptRequest == null){
            new RuntimeException("数据为空");
        }

        int data = friendService.acceptFriend(friendAcceptRequest);

        return Result.ok(data);
    }

    @PostMapping("delete")
    public Result deleteFriend(@RequestBody FriendRequest friendRequest){
        if (friendRequest == null){
            new RuntimeException("没有参数");
        }

        int data = friendService.deleteFriend(friendRequest);

        return Result.ok(data);
    }

    @GetMapping("num")
    public Result<Integer> getFriendNum(HttpServletRequest request){
        User loginUser = userService.getLoginUser(request);
        int data = friendService.getFriendNum(loginUser.getId());

        return Result.ok(data);
    }
}
