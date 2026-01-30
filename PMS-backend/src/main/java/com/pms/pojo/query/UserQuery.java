package com.pms.pojo.query;

import lombok.Data;

import java.util.List;

@Data
public class UserQuery {
    String searchText;

    List<Long> idList;

    List<String> tags;
}
