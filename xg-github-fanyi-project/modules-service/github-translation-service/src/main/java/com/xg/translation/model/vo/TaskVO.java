package com.xg.translation.model.vo;

import com.xg.common.entity.model.entity.TranslationTask;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 翻译任务响应对象
 * 对应接口：POST /task/start（返回 taskId）、GET /task/{taskId}、GET /task/list
 */
@Data
public class TaskVO {

    /**
     * 任务主键 ID（雪花算法）
     */
    private Long id;

    /**
     * 关联仓库 ID
     */
    private Long repoId;

    /**
     * 仓库全名，格式为 owner/repo，如 octocat/my-project
     * 从 repository 表联查填充
     */
    private String repoFullName;

    /**
     * 任务类型
     * 0 = 全量翻译
     * 1 = 增量翻译
     */
    private Integer taskType;

    /**
     * 任务当前状态
     * 0 = 待执行
     * 1 = 执行中
     * 2 = 成功
     * 3 = 失败
     */
    private Integer status;

    /**
     * 需要翻译的文件总数（文件数 × 目标语言数）
     * 前端可用于计算进度百分比：translatedFiles / totalFiles * 100
     */
    private Integer totalFiles;

    /**
     * 已完成翻译的文件数，实时更新
     */
    private Integer translatedFiles;

    /**
     * 目标语言列表快照，如 ["en","ja"]
     * 反映任务创建时的语言配置，与仓库当前配置无关
     */
    private List<String> targetLanguages;

    /**
     * 任务失败时的错误描述
     * status=3 时有值，其他状态为 null
     */
    private String errorMessage;

    /**
     * 任务开始执行时间
     * status=0（待执行）时为 null
     */
    private LocalDateTime startedAt;

    /**
     * 任务完成时间
     * status=2 或 3 时有值，其他状态为 null
     */
    private LocalDateTime finishedAt;

    /**
     * 任务创建时间
     */
    private LocalDateTime createTime;

    /**
     * 将 TranslationTask 实体转换为 TaskVO
     * repoFullName 需在 Service 层单独填充
     */
    public static TaskVO of(TranslationTask task) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setRepoId(task.getRepoId());
        vo.setTaskType(task.getTaskType());
        vo.setStatus(task.getStatus());
        vo.setTotalFiles(task.getTotalFiles());
        vo.setTranslatedFiles(task.getTranslatedFiles());
        vo.setTargetLanguages(task.getTargetLanguages());
        vo.setErrorMessage(task.getErrorMessage());
        vo.setStartedAt(task.getStartedAt());
        vo.setFinishedAt(task.getFinishedAt());
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }
}
