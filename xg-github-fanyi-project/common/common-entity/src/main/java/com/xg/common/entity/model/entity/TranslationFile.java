package com.xg.common.entity.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 翻译文件明细表
 * 每条记录对应一个文件的一种目标语言翻译任务
 * totalFiles = 待翻译文件数 × 目标语言数（每个文件×语言组合各一条）
 */
@TableName(value = "translation_file")
@Data
public class TranslationFile {

    /**
     * 主键 ID（雪花算法，分布式唯一，由 MyBatisPlus 自动生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属翻译任务 ID，关联 translation_task 表
     */
    private Long taskId;

    /**
     * 所属仓库 ID，冗余字段，便于按仓库查询，关联 repository 表
     */
    private Long repoId;

    /**
     * 源文件相对路径（相对于仓库根目录），如 docs/guide.md、README.md
     */
    private String filePath;

    /**
     * 目标翻译语言代码，如 en、ja、ko
     * 翻译结果将提交到 translations/{targetLanguage}/{filePath}
     */
    private String targetLanguage;

    /**
     * 文件翻译状态
     * 0 = 待翻译（已创建，等待处理）
     * 1 = 翻译中（当前正在调用 AI 翻译）
     * 2 = 成功（翻译完成并已提交到 GitHub）
     * 3 = 失败（翻译或提交过程中发生错误）
     */
    private Integer status;

    /**
     * 单文件翻译失败时的错误原因
     * 状态为 3（失败）时有值，用于 SSE 进度事件推送和问题排查
     */
    private String errorMessage;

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
