package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.pojo.Type;
import com.pms.pojo.vo.TagVO;
import com.pms.service.TagService;
import com.pms.pojo.Tag;
import com.pms.mapper.TagMapper;
import com.pms.service.TypeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【tag(标签)】的数据库操作Service实现
* @createDate 2025-12-18 13:06:59
*/
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag>
    implements TagService {
    @Resource
    private TagMapper tagMapper;
    @Resource
    private TypeService typeService;

    @Override
    public List<TagVO> getTags() {
        List<TagVO> tags = tagMapper.selectTags();
        return tags;
    }

    @Override
    public int updateTag(Tag tag) {
        return tagMapper.updateById(tag);
    }

    @Override
    public int addTag(Tag tag) {
        QueryWrapper<Type> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",tag.getTypeId());
        Type type = typeService.getOne(queryWrapper);

        if (type == null) return 0;

        return tagMapper.insert(tag);
    }
}




