package com.xg.common.core.utils;

/**
 * SQL 工具
 */
public class SqlUtils {

    /**
     * 校验排序字段是否合法（防止 SQL 注入）
     * 不允许包含 = ( ) 空格 等特殊字符
     *
     * @param sortField 排序字段名
     * @return 合法返回 true
     */
    public static boolean validSortField(String sortField) {
        if (sortField == null || sortField.isBlank()) {
            return false;
        }
        return !sortField.contains("=")
                && !sortField.contains("(")
                && !sortField.contains(")")
                && !sortField.contains(" ");
    }
}
