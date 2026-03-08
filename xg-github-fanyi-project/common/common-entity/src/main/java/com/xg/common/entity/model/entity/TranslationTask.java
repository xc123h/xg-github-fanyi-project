package com.xg.common.entity.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 翻译任务表
 * 记录每次用户触发翻译的任务信息及执行进度
 */
@TableName(value = "translation_task", autoResultMap = true)
@Data
public class TranslationTask {

    /**
     * 主键 ID（雪花算法，分布式唯一，由 MyBatisPlus 自动生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 触发该翻译任务的用户 ID，关联 user 表
     */
    private Long userId;

    /**
     * 关联的仓库 ID，关联 repository 表
     */
    private Long repoId;

    /**
     * 任务类型
     * 0 = 全量翻译（翻译所有符合条件的 .md 文件）
     * 1 = 增量翻译（仅翻译自上次以来发生变更的文件）
     */
    private Integer taskType;

    /**
     * 任务当前状态
     * 0 = 待执行（已创建，等待 Kafka 消费）
     * 1 = 执行中（Kafka 消费者正在处理）
     * 2 = 成功（所有文件翻译并提交完成）
     * 3 = 失败（执行过程中出现不可恢复的错误）
     */
    private Integer status;

    /**
     * 需要翻译的文件总数 = 待翻译文件数 × 目标语言数
     * 用于计算进度百分比：progress = translatedFiles / totalFiles * 100
     */
    private Integer totalFiles;

    /**
     * 已完成翻译的文件数，由 Kafka 消费者实时更新
     */
    private Integer translatedFiles;

    /**
     * 任务创建时的目标语言列表快照，JSON 数组存储，如 ["en","ja"]
     * 快照语义：即使后续用户修改仓库配置，历史任务记录仍保持原始语言列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> targetLanguages;

    /**
     * 任务失败时的错误描述信息
     * 状态为 3（失败）时有值，其他状态为 null
     */
    private String errorMessage;

    /**
     * 任务开始执行时间（Kafka 消费者开始处理的时间点）
     */
    private LocalDateTime startedAt;

    /**
     * 任务完成时间（所有文件处理完成并提交 GitHub 后的时间点）
     */
    private LocalDateTime finishedAt;

    /**
     * 记录创建时间，由 MyBatisPlus 自动填充（INSERT 时赋值）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 记录最后更新时间，由 MyBatisPlus 自动填充（INSERT 和 UPDATE 时赋值）
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志（0=未删除，1=已删除）
     * MyBatisPlus 查询时自动过滤已删除数据
     */
    @TableLogic
    private Integer isDeleted;
}
