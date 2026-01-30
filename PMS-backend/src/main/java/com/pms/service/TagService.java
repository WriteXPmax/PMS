package com.pms.service;

import com.pms.pojo.Tag;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.pojo.vo.TagVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 吴勇炼
* @description 针对表【tag(标签)】的数据库操作Service
* @createDate 2025-12-18 13:06:59
*/
public interface TagService extends IService<Tag> {
    List<TagVO> getTags();

    int updateTag(Tag tag);

    int addTag(Tag tag);
}
