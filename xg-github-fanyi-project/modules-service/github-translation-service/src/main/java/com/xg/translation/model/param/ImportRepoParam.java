package com.xg.translation.model.param;

import lombok.Data;

/**
 * 导入仓库请求参数
 * 对应接口：POST /repo/import
 */
@Data
public class ImportRepoParam {

    /**
     * GitHub 仓库完整 URL（必填）
     * 支持格式：https://github.com/owner/repo-name
     * 系统将自动解析 owner 和 repo 名称，并调用 GitHub API 验证仓库可访问性
     */
    private String repoUrl;
}
