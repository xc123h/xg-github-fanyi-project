package com.xg.common.core.page;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应结果，对应 API 文档中各列表接口的 data 结构：
 * {"total": 50, "list": [...]}
 */
@Data
public class PageResult<T> implements Serializable {

    /** 总记录数 */
    private Long total;

    /** 当前页数据 */
    private List<T> list;

    public static <T> PageResult<T> of(Long total, List<T> list) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setList(list);
        return result;
    }
}
