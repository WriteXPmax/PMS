package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.pojo.Type;
import com.pms.service.TypeService;
import com.pms.mapper.TypeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
* @author 吴勇炼
* @description 针对表【type(种类)】的数据库操作Service实现
* @createDate 2026-01-17 21:26:49
*/
@Service
public class TypeServiceImpl extends ServiceImpl<TypeMapper, Type>
    implements TypeService{
    @Resource
    private TypeMapper typeMapper;

    @Override
    public int updateType(Type type) {
        return typeMapper.updateById(type);
    }

    @Override
    public int addType(Type type) {
        return typeMapper.insert(type);
    }
}




