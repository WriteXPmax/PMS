package com.pms.mapper;

import com.pms.pojo.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 吴勇炼
* @description 针对表【user(用户)】的数据库操作Mapper
* @createDate 2025-12-22 16:21:24
* @Entity generator.mapper.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {
    Long getMaxId();
}




