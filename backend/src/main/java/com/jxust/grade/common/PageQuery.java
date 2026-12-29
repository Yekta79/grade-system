package com.jxust.grade.common;

import lombok.Data;

/**
 * 分页查询参数基类，所有列表接口统一使用 page/size 进行分页
 */
@Data
public class PageQuery {

    private Integer page = 1;
    private Integer size = 10;
    /** 关键字模糊查询条件 */
    private String keyword;

    public int getOffset() {
        int p = page == null || page < 1 ? 1 : page;
        return (p - 1) * getLimit();
    }

    public int getLimit() {
        int s = size == null || size < 1 ? 10 : size;
        return Math.min(s, 200);
    }

    public String getLikeKeyword() {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.trim() + "%";
    }
}
