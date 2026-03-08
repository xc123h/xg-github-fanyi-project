package com.xg.translation.model.param;

import lombok.Data;

/**
 * 触发翻译任务请求参数
 * 对应接口：POST /task/start
 * 触发前需确保仓库已完成翻译配置（设置了目标语言）
 */
@Data
public class StartTaskParam {

    /**
     * 要执行翻译的仓库 ID（必填）
     * 必须是当前登录用户自己导入的仓库
     */
    private Long repoId;

    /**
     * 任务类型（必填）
     * 0 = 全量翻译：翻译仓库中所有符合条件的 .md 文件
     * 1 = 增量翻译：仅翻译自上次翻译以来发生变更的 .md 文件（基于 Commit SHA 对比）
     */
    private Integer taskType;
}
