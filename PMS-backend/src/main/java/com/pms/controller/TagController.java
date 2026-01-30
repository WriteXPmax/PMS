package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pms.pojo.Tag;
import com.pms.pojo.vo.TagVO;
import com.pms.service.TagService;
import com.pms.service.UserService;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("tag")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class TagController {
    @Resource
    private TagService tagService;
    @Resource
    private UserService userService;

    @GetMapping("list")
    public Result<List<TagVO>> listTags(){
        List<TagVO> tags = tagService.getTags();
        return Result.ok(tags);
    }

    @PostMapping("update")
    public Result updateTag(@RequestBody Tag tag){
        int data = tagService.updateTag(tag);
        return Result.ok(data);
    }

    @PostMapping("add")
    public Result addTag(@RequestBody Tag tag){
        int data = tagService.addTag(tag);
        return Result.ok(data);
    }

    @PostMapping("delete")
    public Result deleteTag(@RequestParam Long id){
        QueryWrapper userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("id",id);
        Tag tag = tagService.getOne(userQueryWrapper);

        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.like("tags",tag.getTagName());
        Long count = userService.count(queryWrapper);
        if(count > 0){
            return Result.build(null, ResultCodeEnum.IN_USER);
        }

        boolean data = tagService.removeById(id);
        return Result.ok(data);
    }

}
