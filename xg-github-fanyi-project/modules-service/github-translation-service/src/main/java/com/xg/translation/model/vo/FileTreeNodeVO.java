package com.xg.translation.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 仓库文件树节点响应对象
 * 对应接口：GET /repo/{id}/file-tree
 * 仅返回 .md 文件和目录节点，代码文件不包含在内
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileTreeNodeVO {

    /**
     * 文件或目录的相对路径（相对于仓库根目录）
     * 文件示例：README.md、docs/guide.md
     * 目录示例：docs/
     */
    private String path;

    /**
     * 节点类型
     * file = 文件（.md 文件）
     * dir  = 目录
     */
    private String type;

    /**
     * 文件大小（字节）
     * 文件类型时为实际大小；目录类型时为 0
     */
    private long size;
}
