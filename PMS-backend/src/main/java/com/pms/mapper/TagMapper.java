package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.pojo.Tag;
import com.pms.pojo.vo.TagVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【tag(标签)】的数据库操作Mapper
* @createDate 2025-12-18 13:06:59
* @Entity generator.mapper.Tag
*/
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    List<TagVO> selectTags();
}




