package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pms.pojo.Type;
import com.pms.service.TagService;
import com.pms.service.TypeService;
import com.pms.utils.Result;
import com.pms.utils.ResultCodeEnum;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("type")
@CrossOrigin(origins = "http://localhost:5173/", allowCredentials = "true")
public class TypeController {
    @Resource
    private TypeService typeService;
    @Resource
    private TagService tagService;

    @GetMapping("list")
    public Result<List<Type>> listTypes(){
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_delete",0);
        List<Type> types = typeService.list(queryWrapper);

        return Result.ok(types);
    }

    @PostMapping("update")
    public Result updateType(@RequestBody Type type){
        int data = typeService.updateType(type);
        return Result.ok(data);
    }

    @PostMapping("add")
    public Result addType(@RequestBody Type type){
        int data = typeService.addType(type);
        return Result.ok(data);
    }

    @PostMapping("delete")
    public Result deleteType(@RequestParam Long id){
        QueryWrapper queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type_id",id);
        Long count = tagService.count(queryWrapper);
        if(count > 0){
            return Result.build(null, ResultCodeEnum.IN_USER);
        }

        boolean data = typeService.removeById(id);
        return Result.ok(data);
    }
}
