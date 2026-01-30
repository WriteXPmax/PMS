package com.pms.service;

import com.pms.pojo.Type;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 吴勇炼
* @description 针对表【type(种类)】的数据库操作Service
* @createDate 2026-01-17 21:26:49
*/
public interface TypeService extends IService<Type> {
    int updateType(Type type);

    int addType(Type type);
}
